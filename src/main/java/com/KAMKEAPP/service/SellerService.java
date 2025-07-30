package com.KAMKEAPP.service;

import com.KAMKEAPP.DTOs.BrandDTO;
import com.KAMKEAPP.DTOs.ProductDTO;
import com.KAMKEAPP.DTOs.SellerDTO;
import com.KAMKEAPP.DTOs.SpecificationDTO;
import com.KAMKEAPP.model.Brand;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.SellerProduct;
import com.KAMKEAPP.repo.BrandRepository;
import com.KAMKEAPP.repo.SellerProductRepository;
import com.KAMKEAPP.repo.SellerRepository;

import java.util.ArrayList;
import java.util.*;
import java.util.List;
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
	BrandRepository brandRepository;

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

	public List<ProductDTO> getProductsWithSellerByBrand(String brand) {
		List<SellerProduct> products = sellerProductRepository.findByBrandNameIgnoreCase(brand);

		return products.stream().map(product -> {
			Optional<Seller> optionalSeller = sellerRepository.findByUsername(product.getUsername());
			List<Brand> brandList = brandRepository.findByBrandName(product.getBrandName());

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

			// Set Seller details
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

			// Set Brand details (using first matching brand if available)
			if (!brandList.isEmpty()) {
				Brand brandEntity = brandList.get(0);
				BrandDTO brandDTO = new BrandDTO();
				brandDTO.setBrandName(brandEntity.getBrandName());
				brandDTO.setBrandLogo(brandEntity.getBrandLogo());
				brandDTO.setBrandDescription(brandEntity.getBrandDescription());
				brandDTO.setTypeOfBrand(brandEntity.getTypeOfBrand());

				productDTO.setBrandDetails(brandDTO);
			}

			return productDTO;
		}).collect(Collectors.toList());
	}

	public List<Seller> findByFlagOrderByCreatedAtDesc(boolean flag) {
		// TODO Auto-generated method stub
		return sellerRepository.findByFlagOrderByCreatedAtDesc(flag);
	}

}
