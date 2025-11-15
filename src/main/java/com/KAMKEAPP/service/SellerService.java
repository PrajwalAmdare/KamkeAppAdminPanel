package com.KAMKEAPP.service;

import com.KAMKEAPP.DTOs.BrandDTO;
import com.KAMKEAPP.DTOs.ProductDTO;
import com.KAMKEAPP.DTOs.SellerDTO;
import com.KAMKEAPP.DTOs.SellerFullAnalyticsDTO;
import com.KAMKEAPP.DTOs.SpecificationDTO;
import com.KAMKEAPP.model.Brand;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.SellerAnalyticsEvent.EventType;
import com.KAMKEAPP.model.SellerProduct;
import com.KAMKEAPP.repo.BrandRepository;
import com.KAMKEAPP.repo.SellerAnalyticsEventRepository;
import com.KAMKEAPP.repo.SellerProductRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.model.SellerAnalyticsEvent;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class SellerService {
	@Autowired
	private SellerRepository sellerRepository;

	@Autowired
	private SellerProductRepository sellerProductRepository;

	@Autowired
	private CustomerService customerService;

	@Autowired
	private BrandRepository brandRepository;

	@Autowired
	private SellerAnalyticsEventRepository analyticsRepo;

	public Seller registerSeller(Seller seller) {
		if (this.sellerRepository.findByEmail(seller.getEmail()).isPresent())
			throw new RuntimeException("Email already in use!");
		if (this.sellerRepository.findByMobileNo(seller.getMobileNo()).isPresent())
			throw new RuntimeException("Mobile number already in use!");
		return (Seller) this.sellerRepository.save(seller);
	}

	public Optional<Seller> getSellerById(Long id) {
		return this.sellerRepository.findById(id);
	}

	public List<Seller> getAllSellers() {
		return this.sellerRepository.findAllByOrderByCreatedAtDesc();
	}

	public Seller updateSeller(Long id, Seller sellerDetails) {
		return (Seller) this.sellerRepository.findById(id).map(existingSeller -> {
			BeanUtils.copyProperties(sellerDetails, existingSeller, new String[] { "id" });
			return (Seller) this.sellerRepository.save(existingSeller);
		}).orElseThrow(() -> new RuntimeException("Seller not found with id: " + id));
	}

	public void deleteSeller(Long id) {
		if (!this.sellerRepository.existsById(id))
			throw new RuntimeException("Seller not found with id: " + id);
		this.sellerRepository.deleteById(id);
	}

	public Optional<Seller> findById(Long id) {
		return this.sellerRepository.findById(id);
	}

	public Optional<Seller> findByUsername(String username) {
		return this.sellerRepository.findByUsername(username);
	}

	public void save(Seller seller) {
		this.sellerRepository.save(seller);
	}

	public long count() {
		return this.sellerRepository.count();
	}

	public long countByFlag(boolean b) {
		return this.sellerRepository.countByFlag(true);
	}

	public SellerService(SellerProductRepository sellerProductRepository) {
		this.sellerProductRepository = sellerProductRepository;
	}

	public List<ProductDTO> getAllSellersWithProducts() {
		// Fetch all products (you can adjust the query based on your needs)
		List<SellerProduct> products = sellerProductRepository.findAll();

		return products.stream().map(product -> {
			// Fetch seller info based on the product's username using Optional
			Optional<Seller> optionalSeller = sellerRepository.findByUsername(product.getUsername());

			// Mapping SellerProduct to ProductDTO
			ProductDTO productDTO = new ProductDTO();
			productDTO.setId(product.getId());
			productDTO.setUsername(product.getUsername());
			productDTO.setBrandName(product.getBrandName());
			productDTO.setProductName(product.getProductName());
			productDTO.setModelNumber(product.getModelNumber());
			productDTO.setProductUOM(product.getProductUOM());
			productDTO.setServiceCategory(product.getServiceCategory());
			productDTO.setCategory(product.getCategory());
			productDTO.setSubCategory(product.getSubCategory());
			productDTO.setProductType(product.getProductType());
			productDTO.setProductUse(product.getProductUse());
			productDTO.setProductDescription(product.getProductDescription());
			productDTO.setFeatures(product.getFeatures());
			productDTO.setSpecifications(product.getSpecifications());
			productDTO.setWarranty(product.getWarranty());
			productDTO.setImageUrl(product.getImageUrl());
			productDTO.setPrice(product.getPrice());
			productDTO.setUnits(product.getUnits());

			// Only set seller details if seller exists
			optionalSeller.ifPresent(seller -> {
				SellerDTO sellerDTO = new SellerDTO();
				sellerDTO.setId(seller.getId());
				sellerDTO.setUsername(seller.getUsername());
				sellerDTO.setName(seller.getName());
				sellerDTO.setEmail(seller.getEmail());
				sellerDTO.setMobileNo(seller.getMobileNo());
				sellerDTO.setAddress(seller.getAddress());
				sellerDTO.setShopName(seller.getShopName());
				sellerDTO.setSellerType(seller.getSellerType());
				sellerDTO.setShopOpenTime(seller.getShopOpenTime());
				sellerDTO.setShopCloseTime(seller.getShopCloseTime());
				sellerDTO.setFlag(seller.isFlag());

				productDTO.setSeller(sellerDTO);
			});

			return productDTO;
		}).collect(Collectors.toList());
	}

	@Transactional
	public List<SellerProduct> saveSellerProducts(List<SellerProduct> products, String sellerUsername) {

		Seller seller = sellerRepository.findByUsername(sellerUsername)
				.orElseThrow(() -> new IllegalArgumentException("Seller '" + sellerUsername + "' not found."));

		Set<String> seenInRequest = new HashSet<>();
		for (SellerProduct p : products) {
			String model = Optional.ofNullable(p.getModelNumber()).orElse("").trim();
			if (model.isEmpty()) { // OK in Java 8
				throw new IllegalArgumentException("Model number is required for every product.");
			}
			if (!seenInRequest.add(model.toLowerCase())) {
				throw new IllegalArgumentException("Duplicate modelNumber '" + model + "' in the request.");
			}
		}

		List<String> models = products.stream().map(p -> p.getModelNumber().trim()).collect(Collectors.toList());

		List<SellerProduct> alreadyPresent = sellerProductRepository.findBySellerAndModelNumberIn(seller, models);

		if (!alreadyPresent.isEmpty()) {
			String dupes = alreadyPresent.stream().map(SellerProduct::getModelNumber).collect(Collectors.joining(", "));
			throw new IllegalArgumentException("Model numbers already exist for this seller: " + dupes);
		}

		products.forEach(p -> {
			p.setSeller(seller);
			p.setUsername(sellerUsername); // legacy field
		});

		return sellerProductRepository.saveAll(products);
	}

	public List<SellerProduct> getAllSellerProducts() {

		return this.sellerProductRepository.findAll();
	}

	public SellerProduct getSellerProductById(Long id) {
		Optional<SellerProduct> optional = this.sellerProductRepository.findById(id);
		return optional.orElse(null);
	}

	public SellerProduct updateSellerProduct(Long id, SellerProduct updated) {
		return this.sellerProductRepository.findById(id).map(existing -> {
			updated.setId(existing.getId());
			return (SellerProduct) this.sellerProductRepository.save(updated);
		}).orElse(null);
	}

	public boolean deleteSellerProduct(Long id) {
		if (this.sellerProductRepository.existsById(id)) {
			this.sellerProductRepository.deleteById(id);
			return true;
		}
		return false;
	}

	public List<ProductDTO> getProductsWithSellerByCategory(String category, double userLat, double userLon) {
		List<SellerProduct> products = sellerProductRepository.findByCategoryIgnoreCase(category);
		return mapProductsToDTO(products, userLat, userLon);
	}

	public List<ProductDTO> getProductsWithSellerByBrand(String brand, double userLat, double userLon) {
		List<SellerProduct> products = sellerProductRepository.findByBrandNameIgnoreCase(brand);
		return mapProductsToDTO(products, userLat, userLon);
	}

	public List<Seller> findByFlagOrderByCreatedAtDesc(boolean flag) {
		// TODO Auto-generated method stub
		return sellerRepository.findByFlagOrderByCreatedAtDesc(flag);
	}

	public List<String> getSellerProductCategories() {
		return sellerProductRepository.getSellerProductCategories();
	}

	private List<ProductDTO> mapProductsToDTO(List<SellerProduct> products, double userLat, double userLon) {
		if (products == null || products.isEmpty()) {
			return Collections.emptyList();
		}

		return products.stream().map(product -> {
			ProductDTO dto = new ProductDTO();
			dto.setId(product.getId());
			dto.setUsername(product.getUsername());
			dto.setBrandName(product.getBrandName());
			dto.setProductName(product.getProductName());
			dto.setModelNumber(product.getModelNumber());
			dto.setProductUOM(product.getProductUOM());
			dto.setServiceCategory(product.getServiceCategory());
			dto.setCategory(product.getCategory());
			dto.setSubCategory(product.getSubCategory());
			dto.setProductType(product.getProductType());
			dto.setProductUse(product.getProductUse());
			dto.setProductDescription(product.getProductDescription());
			dto.setFeatures(product.getFeatures());
			dto.setSpecifications(product.getSpecifications());
			dto.setWarranty(product.getWarranty());
			dto.setImageUrl(product.getImageUrl());
			dto.setPrice(product.getPrice());
			dto.setUnits(product.getUnits());

			// ✅ Seller Info
			sellerRepository.findByUsername(product.getUsername()).ifPresent(seller -> {
				SellerDTO sellerDTO = new SellerDTO();
				sellerDTO.setId(seller.getId());
				sellerDTO.setUsername(seller.getUsername());
				sellerDTO.setName(seller.getName());
				sellerDTO.setEmail(seller.getEmail());
				sellerDTO.setMobileNo(seller.getMobileNo());
				sellerDTO.setAddress(seller.getAddress());
				sellerDTO.setShopName(seller.getShopName());
				sellerDTO.setSellerType(seller.getSellerType());
				sellerDTO.setShopOpenTime(seller.getShopOpenTime());
				sellerDTO.setShopCloseTime(seller.getShopCloseTime());
				sellerDTO.setFlag(seller.isFlag());
				sellerDTO.setLatitude(seller.getLatitude());
				sellerDTO.setLongitude(seller.getLongitude());
				dto.setSeller(sellerDTO);

				// ✅ Distance
				try {
					if (seller.getLatitude() != null && seller.getLongitude() != null) {
						double sellerLat = Double.parseDouble(seller.getLatitude());
						double sellerLon = Double.parseDouble(seller.getLongitude());
						dto.setDistance(customerService.getDistanceByFormula(userLat, userLon, sellerLat, sellerLon));
					}
				} catch (Exception e) {
					dto.setDistance(Double.MAX_VALUE); // fallback
				}
			});

			// ✅ Brand Info
			brandRepository.findByBrandName(product.getBrandName()).stream().findFirst().ifPresent(brandEntity -> {
				BrandDTO brandDTO = new BrandDTO();
				brandDTO.setBrandName(brandEntity.getBrandName());
				brandDTO.setBrandLogo(brandEntity.getBrandLogo());
				brandDTO.setBrandDescription(brandEntity.getBrandDescription());
				brandDTO.setTypeOfBrand(brandEntity.getTypeOfBrand());
				dto.setBrandDetails(brandDTO);
			});

			return dto;
		})
				// ✅ Filter within 500 km (if distance calculated)
				.filter(dto -> dto.getDistance() > 0 && dto.getDistance() <= 500)
				// ✅ Sort nearest first
				.sorted(Comparator.comparingDouble(ProductDTO::getDistance)).collect(Collectors.toList());
	}


	public void recordSellerProfileView(Long sellerId, Long customerId) {
	    Seller seller = sellerRepository.findById(sellerId)
	            .orElseThrow(() -> new RuntimeException("Seller not found"));

	    SellerAnalyticsEvent event = new SellerAnalyticsEvent();
	    event.setSeller(seller);
	    event.setEventType(SellerAnalyticsEvent.EventType.PROFILE_VIEW);
	    event.setTimestamp(LocalDateTime.now());
	    event.setCustomerId(customerId);
	    analyticsRepo.save(event);
	}

	public void recordProductView(Long sellerId, Long productId, Long customerId) {
	    Seller seller = sellerRepository.findById(sellerId)
	            .orElseThrow(() -> new RuntimeException("Seller not found"));
	    SellerProduct product = sellerProductRepository.findById(productId)
	            .orElseThrow(() -> new RuntimeException("Product not found"));

	    SellerAnalyticsEvent event = new SellerAnalyticsEvent();
	    event.setSeller(seller);
	    event.setProduct(product);
	    event.setEventType(SellerAnalyticsEvent.EventType.PRODUCT_SEARCH);
	    event.setTimestamp(LocalDateTime.now());
	    event.setCustomerId(customerId);
	    analyticsRepo.save(event);
	}

	// Record seller appearance in search (search result shown)
	public void recordSellerSearchAppearance(Long sellerId, Long customerId) {
	    Seller seller = sellerRepository.findById(sellerId)
	        .orElseThrow(() -> new RuntimeException("Seller not found"));
	    SellerAnalyticsEvent event = new SellerAnalyticsEvent();
	    event.setSeller(seller);
	    event.setEventType(SellerAnalyticsEvent.EventType.SEARCH_RESULT);
	    event.setTimestamp(LocalDateTime.now());
	    event.setCustomerId(customerId);
	    analyticsRepo.save(event);
	}

	
	public Map<String, Long> getSellerProfileViewStats(Long sellerId) {
	    Seller seller = sellerRepository.findById(sellerId)
	            .orElseThrow(() -> new RuntimeException("Seller not found"));

	    LocalDateTime now = LocalDateTime.now();
	    Map<String, Long> stats = new HashMap<>();
	    stats.put("lastWeek", analyticsRepo.countBySellerAndEventTypeAndTimestampBetween(
	            seller, SellerAnalyticsEvent.EventType.PROFILE_VIEW, now.minusDays(7), now));
	    stats.put("lastMonth", analyticsRepo.countBySellerAndEventTypeAndTimestampBetween(
	            seller, SellerAnalyticsEvent.EventType.PROFILE_VIEW, now.minusDays(30), now));
	    stats.put("last90Days", analyticsRepo.countBySellerAndEventTypeAndTimestampBetween(
	            seller, SellerAnalyticsEvent.EventType.PROFILE_VIEW, now.minusDays(90), now));
	    stats.put("total", analyticsRepo.countBySellerAndEventType(
	            seller, SellerAnalyticsEvent.EventType.PROFILE_VIEW));
	    return stats;
	}

	
	
	public List<SellerProduct> getTopViewedProducts(Long sellerId, int limit) {
	    Seller seller = sellerRepository.findById(sellerId)
	            .orElseThrow(() -> new RuntimeException("Seller not found"));
	    LocalDateTime now = LocalDateTime.now();
	    LocalDateTime periodStart = now.minusDays(90); // example period

	    List<Object[]> results = analyticsRepo.findTopProductsByViews(
	            seller, SellerAnalyticsEvent.EventType.PROFILE_VIEW, periodStart, now);

	    return results.stream()
	            .limit(limit)
	            .map(r -> (SellerProduct) r[0])
	            .collect(Collectors.toList());
	}

	public SellerProduct getMostSearchedProduct(Long sellerId) {
	    List<Object[]> results = analyticsRepo.findTopSearchedProducts(
	            sellerId, SellerAnalyticsEvent.EventType.PRODUCT_SEARCH);
	    return (!results.isEmpty() && results.get(0)[0] instanceof SellerProduct)
	            ? (SellerProduct) results.get(0)[0]
	            : null;
	}

	public long getSearchAppearanceCount(Long sellerId) {
	    Seller seller = sellerRepository.findById(sellerId)
	        .orElseThrow(() -> new RuntimeException("Seller not found"));
	    return analyticsRepo.countBySellerAndEventType(seller, SellerAnalyticsEvent.EventType.SEARCH_RESULT);
	}


	public long getUniqueCustomerProfileViews(Long sellerId) {
	    return analyticsRepo.countDistinctProfileViewers(
	            sellerId, SellerAnalyticsEvent.EventType.PROFILE_VIEW);
	}

	public SellerFullAnalyticsDTO getSellerFullAnalytics(Long sellerId, int limit) {
	    Map<String, Long> profileViewStats = getSellerProfileViewStats(sellerId);
	    List<SellerProduct> topProducts = getTopViewedProducts(sellerId, limit);
	    SellerProduct mostSearchedProduct = getMostSearchedProduct(sellerId);
	    long searchAppearanceCount = getSearchAppearanceCount(sellerId);
	    long uniqueCustomerProfileViews = getUniqueCustomerProfileViews(sellerId);

	    return new SellerFullAnalyticsDTO(profileViewStats, topProducts, mostSearchedProduct,
	            searchAppearanceCount, uniqueCustomerProfileViews);
	}


}
