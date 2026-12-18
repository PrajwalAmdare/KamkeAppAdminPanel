/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.transaction.Transactional
 *  org.springframework.beans.BeanUtils
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.KAMKEAPP.service;

import com.KAMKEAPP.DTOs.BrandDTO;
import com.KAMKEAPP.DTOs.ProductDTO;
import com.KAMKEAPP.DTOs.SellerDTO;
import com.KAMKEAPP.DTOs.SellerFullAnalyticsDTO;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.SellerAnalyticsEvent;
import com.KAMKEAPP.model.SellerProduct;
import com.KAMKEAPP.repo.BrandRepository;
import com.KAMKEAPP.repo.SellerAnalyticsEventRepository;
import com.KAMKEAPP.repo.SellerProductRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.service.CustomerService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.transaction.Transactional;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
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
        if (this.sellerRepository.findByEmail(seller.getEmail()).isPresent()) {
            throw new RuntimeException("Email already in use!");
        }
        Optional<Seller> existingMobile = this.sellerRepository.findFirstByMobileNoOrderByIdDesc(seller.getMobileNo());
        if (existingMobile.isPresent() || this.sellerRepository.findByMobileNo(seller.getMobileNo()).isPresent()) {
            throw new RuntimeException("Mobile number already in use!");
        }
        return (Seller)this.sellerRepository.save(seller);
    }

    public Optional<Seller> getSellerById(Long id) {
        return this.sellerRepository.findById(id);
    }

    public List<Seller> getAllSellers() {
        return this.sellerRepository.findAllByOrderByCreatedAtDesc();
    }

    public Seller updateSeller(Long id, Seller sellerDetails) {
        return this.sellerRepository.findById(id).map(existingSeller -> {
            BeanUtils.copyProperties(sellerDetails, existingSeller, (String[])new String[]{"id"});
            return (Seller)this.sellerRepository.save(existingSeller);
        }).orElseThrow(() -> new RuntimeException("Seller not found with id: " + id));
    }

    public void deleteSeller(Long id) {
        if (!this.sellerRepository.existsById(id)) {
            throw new RuntimeException("Seller not found with id: " + id);
        }
        this.sellerRepository.deleteById(id);
    }

    public Optional<Seller> findById(Long id) {
        return this.sellerRepository.findById(id);
    }

    public Optional<Seller> findByUsername(String username) {
        Optional<Seller> first = this.sellerRepository.findFirstByUsernameOrderByIdDesc(username);
        return first.isPresent() ? first : this.sellerRepository.findByUsername(username);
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
        List<SellerProduct> products = this.sellerProductRepository.findAll();
        return products.stream().map(product -> {
            Optional<Seller> optionalSeller = findByUsername(product.getUsername());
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
            productDTO.setMsq(product.getMsq());
            productDTO.setMadeInCountry(product.getMadeInCountry());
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
        Seller seller = findByUsername(sellerUsername).orElseThrow(() -> new IllegalArgumentException("Seller '" + sellerUsername + "' not found."));
        HashSet<String> seenInRequest = new HashSet<String>();
        for (SellerProduct p2 : products) {
            String model = Optional.ofNullable(p2.getModelNumber()).orElse("").trim();
            if (model.isEmpty()) {
                throw new IllegalArgumentException("Model number is required for every product.");
            }
            if (seenInRequest.add(model.toLowerCase())) continue;
            throw new IllegalArgumentException("Duplicate modelNumber '" + model + "' in the request.");
        }
        List<String> models = products.stream().map(p -> p.getModelNumber().trim()).collect(Collectors.toList());
        List<SellerProduct> alreadyPresent = this.sellerProductRepository.findBySellerAndModelNumberIn(seller, models);
        if (!alreadyPresent.isEmpty()) {
            String dupes = alreadyPresent.stream().map(SellerProduct::getModelNumber).collect(Collectors.joining(", "));
            throw new IllegalArgumentException("Model numbers already exist for this seller: " + dupes);
        }
        products.forEach(p -> {
            p.setSeller(seller);
            p.setUsername(sellerUsername);
        });
        return this.sellerProductRepository.saveAll(products);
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
            return (SellerProduct)this.sellerProductRepository.save(updated);
        }).orElse(null);
    }

    public boolean deleteSellerProduct(Long id) {
        if (this.sellerProductRepository.existsById(id)) {
            this.sellerProductRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<ProductDTO> getProductsWithSellerByBrand(String brand, double latitude, double longitude, String sortOption) {
        List<SellerProduct> products = this.sellerProductRepository.findByBrandNameIgnoreCase(brand);
        return this.mapProductsToDTO(products, latitude, longitude).stream().sorted((dto1, dto2) -> {
            if ("Low to High".equalsIgnoreCase(sortOption)) {
                return Double.compare(dto1.getDistance(), dto2.getDistance());
            }
            if ("High to Low".equalsIgnoreCase(sortOption)) {
                return Double.compare(dto2.getDistance(), dto1.getDistance());
            }
            return Double.compare(dto1.getDistance(), dto2.getDistance());
        }).collect(Collectors.toList());
    }

    public List<ProductDTO> getProductsWithSellerByCategory(String category, double latitude, double longitude, String sortOption) {
        List<SellerProduct> products = this.sellerProductRepository.findByCategoryIgnoreCase(category);
        return this.mapProductsToDTO(products, latitude, longitude).stream().sorted((dto1, dto2) -> {
            if ("Low to High".equalsIgnoreCase(sortOption)) {
                return Double.compare(dto1.getDistance(), dto2.getDistance());
            }
            if ("High to Low".equalsIgnoreCase(sortOption)) {
                return Double.compare(dto2.getDistance(), dto1.getDistance());
            }
            return Double.compare(dto1.getDistance(), dto2.getDistance());
        }).collect(Collectors.toList());
    }

    public List<Seller> findByFlagOrderByCreatedAtDesc(boolean flag) {
        return this.sellerRepository.findByFlagOrderByCreatedAtDesc(flag);
    }

    public List<String> getSellerProductCategories() {
        return this.sellerProductRepository.getSellerProductCategories();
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
            dto.setMsq(product.getMsq());
            dto.setMadeInCountry(product.getMadeInCountry());
            findByUsername(product.getUsername()).ifPresent(seller -> {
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
                try {
                    if (seller.getLatitude() != null && seller.getLongitude() != null) {
                        double sellerLat = Double.parseDouble(seller.getLatitude());
                        double sellerLon = Double.parseDouble(seller.getLongitude());
                        dto.setDistance(this.customerService.getDistanceByFormula(userLat, userLon, sellerLat, sellerLon));
                    }
                }
                catch (Exception e) {
                    dto.setDistance(Double.MAX_VALUE);
                }
            });
            this.brandRepository.findByBrandName(product.getBrandName()).stream().findFirst().ifPresent(brandEntity -> {
                BrandDTO brandDTO = new BrandDTO();
                brandDTO.setBrandName(brandEntity.getBrandName());
                brandDTO.setBrandLogo(brandEntity.getBrandLogo());
                brandDTO.setBrandDescription(brandEntity.getBrandDescription());
                brandDTO.setTypeOfBrand(brandEntity.getTypeOfBrand());
                dto.setBrandDetails(brandDTO);
            });
            return dto;
        }).filter(dto -> dto.getDistance() >= 0.0).sorted(Comparator.comparingDouble(ProductDTO::getDistance)).collect(Collectors.toList());
    }

    public void recordSellerProfileView(Long sellerId, Long customerId) {
        Seller seller = (Seller)this.sellerRepository.findById(sellerId).orElseThrow(() -> new RuntimeException("Seller not found"));
        SellerAnalyticsEvent event = new SellerAnalyticsEvent();
        event.setSeller(seller);
        event.setEventType(SellerAnalyticsEvent.EventType.PROFILE_VIEW);
        event.setTimestamp(LocalDateTime.now());
        event.setCustomerId(customerId);
        this.analyticsRepo.save(event);
    }

    public void recordProductView(Long sellerId, Long productId, Long customerId) {
        Seller seller = (Seller)this.sellerRepository.findById(sellerId).orElseThrow(() -> new RuntimeException("Seller not found"));
        SellerProduct product = (SellerProduct)this.sellerProductRepository.findById(productId).orElseThrow(() -> new RuntimeException("Product not found"));
        SellerAnalyticsEvent event = new SellerAnalyticsEvent();
        event.setSeller(seller);
        event.setProduct(product);
        event.setEventType(SellerAnalyticsEvent.EventType.PRODUCT_SEARCH);
        event.setTimestamp(LocalDateTime.now());
        event.setCustomerId(customerId);
        this.analyticsRepo.save(event);
    }

    public void recordSellerSearchAppearance(Long sellerId, Long customerId) {
        Seller seller = (Seller)this.sellerRepository.findById(sellerId).orElseThrow(() -> new RuntimeException("Seller not found"));
        SellerAnalyticsEvent event = new SellerAnalyticsEvent();
        event.setSeller(seller);
        event.setEventType(SellerAnalyticsEvent.EventType.SEARCH_RESULT);
        event.setTimestamp(LocalDateTime.now());
        event.setCustomerId(customerId);
        this.analyticsRepo.save(event);
    }

    public Map<String, Long> getSellerProfileViewStats(Long sellerId) {
        Seller seller = (Seller)this.sellerRepository.findById(sellerId).orElseThrow(() -> new RuntimeException("Seller not found"));
        LocalDateTime now = LocalDateTime.now();
        HashMap<String, Long> stats = new HashMap<String, Long>();
        stats.put("lastWeek", this.analyticsRepo.countBySellerAndEventTypeAndTimestampBetween(seller, SellerAnalyticsEvent.EventType.PROFILE_VIEW, now.minusDays(7L), now));
        stats.put("lastMonth", this.analyticsRepo.countBySellerAndEventTypeAndTimestampBetween(seller, SellerAnalyticsEvent.EventType.PROFILE_VIEW, now.minusDays(30L), now));
        stats.put("last90Days", this.analyticsRepo.countBySellerAndEventTypeAndTimestampBetween(seller, SellerAnalyticsEvent.EventType.PROFILE_VIEW, now.minusDays(90L), now));
        stats.put("total", this.analyticsRepo.countBySellerAndEventType(seller, SellerAnalyticsEvent.EventType.PROFILE_VIEW));
        return stats;
    }

    public List<SellerProduct> getTopViewedProducts(Long sellerId, int limit) {
        Seller seller = (Seller)this.sellerRepository.findById(sellerId).orElseThrow(() -> new RuntimeException("Seller not found"));
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime periodStart = now.minusDays(90L);
        List<Object[]> results = this.analyticsRepo.findTopProductsByViews(seller, SellerAnalyticsEvent.EventType.PROFILE_VIEW, periodStart, now);
        return results.stream().limit(limit).map(r -> (SellerProduct)r[0]).collect(Collectors.toList());
    }

    public SellerProduct getMostSearchedProduct(Long sellerId) {
        List<Object[]> results = this.analyticsRepo.findTopSearchedProducts(sellerId, SellerAnalyticsEvent.EventType.PRODUCT_SEARCH);
        return !results.isEmpty() && results.get(0)[0] instanceof SellerProduct ? (SellerProduct)results.get(0)[0] : null;
    }

    public long getSearchAppearanceCount(Long sellerId) {
        Seller seller = (Seller)this.sellerRepository.findById(sellerId).orElseThrow(() -> new RuntimeException("Seller not found"));
        return this.analyticsRepo.countBySellerAndEventType(seller, SellerAnalyticsEvent.EventType.SEARCH_RESULT);
    }

    public long getUniqueCustomerProfileViews(Long sellerId) {
        return this.analyticsRepo.countDistinctProfileViewers(sellerId, SellerAnalyticsEvent.EventType.PROFILE_VIEW);
    }

    public SellerFullAnalyticsDTO getSellerFullAnalytics(Long sellerId, int limit) {
        Map<String, Long> profileViewStats = this.getSellerProfileViewStats(sellerId);
        List<SellerProduct> topProducts = this.getTopViewedProducts(sellerId, limit);
        SellerProduct mostSearchedProduct = this.getMostSearchedProduct(sellerId);
        long searchAppearanceCount = this.getSearchAppearanceCount(sellerId);
        long uniqueCustomerProfileViews = this.getUniqueCustomerProfileViews(sellerId);
        return new SellerFullAnalyticsDTO(profileViewStats, topProducts, mostSearchedProduct, searchAppearanceCount, uniqueCustomerProfileViews);
    }
}


