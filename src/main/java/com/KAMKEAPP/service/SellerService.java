package com.KAMKEAPP.service;


import com.KAMKEAPP.DTOs.ProductDTO;
import com.KAMKEAPP.DTOs.SellerDTO;
import com.KAMKEAPP.DTOs.SpecificationDTO;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.SellerProduct;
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
  
  public Seller registerSeller(Seller seller) {
    if (this.sellerRepository.findByEmail(seller.getEmail()).isPresent())
      throw new RuntimeException("Email already in use!"); 
    if (this.sellerRepository.findByMobileNo(seller.getMobileNo()).isPresent())
      throw new RuntimeException("Mobile number already in use!"); 
    return (Seller)this.sellerRepository.save(seller);
  }
  
  public Optional<Seller> getSellerById(Long id) {
    return this.sellerRepository.findById(id);
  }
  
  public List<Seller> getAllSellers() {
    return this.sellerRepository.findAll();
  }
  
  public Seller updateSeller(Long id, Seller sellerDetails) {
    return (Seller)this.sellerRepository.findById(id).map(existingSeller -> {
          BeanUtils.copyProperties(sellerDetails, existingSeller, new String[] { "id" });
          return (Seller)this.sellerRepository.save(existingSeller);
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
          productDTO.setAboutBrand(product.getAboutBrand());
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
          productDTO.setBrandLogoUrl(product.getBrandLogoUrl());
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

	/*
	 * @Transactional public List<SellerProduct>
	 * saveSellerProducts(List<SellerProduct> products) { for (SellerProduct product
	 * : products) { Optional<Seller> optionalSeller =
	 * sellerRepository.findByUsername(product.getUsername());
	 * 
	 * Seller seller = optionalSeller.orElseThrow(() -> new
	 * IllegalArgumentException("Seller with username " + product.getUsername() +
	 * " not found.") );
	 * 
	 * product.setSeller(seller); } return
	 * sellerProductRepository.saveAll(products); }
	 */
  
  @Transactional
  public List<SellerProduct> saveSellerProducts(List<SellerProduct> products) {
      Map<String, String> seenModelNumbers = new HashMap<>();

      // Step 1: Check for duplicates in request
      for (SellerProduct product : products) {
          String key = product.getUsername() + "_" + product.getModelNumber();
          if (seenModelNumbers.containsKey(key)) {
              throw new IllegalArgumentException("Duplicate modelNumber '" + product.getModelNumber() +
                  "' found in request for seller '" + product.getUsername() + "'.");
          }
          seenModelNumbers.put(key, "exists");
      }

      // Step 2: Check for duplicates in DB
      for (SellerProduct product : products) {
          Seller seller = sellerRepository.findByUsername(product.getUsername())
              .orElseThrow(() -> new IllegalArgumentException("Seller with username " + product.getUsername() + " not found."));

          Optional<SellerProduct> existing =
              sellerProductRepository.findBySellerAndModelNumber(seller, product.getModelNumber());

          if (existing.isPresent()) {
              throw new IllegalArgumentException("Product with modelNumber '" + product.getModelNumber() +
                  "' already exists for seller '" + product.getUsername() + "'.");
          }

          product.setSeller(seller);
      }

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

  public List<ProductDTO> getProductsWithSellerByBrand(String brand) {
	    // Filter products by brand (case-insensitive match)
	    List<SellerProduct> products = sellerProductRepository.findByBrandNameIgnoreCase(brand);

	    return products.stream().map(product -> {
	        Optional<Seller> optionalSeller = sellerRepository.findByUsername(product.getUsername());

	        ProductDTO productDTO = new ProductDTO();
	        productDTO.setId(product.getId());
	        productDTO.setUsername(product.getUsername());
	        productDTO.setBrandName(product.getBrandName());
	        productDTO.setAboutBrand(product.getAboutBrand());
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
	        productDTO.setBrandLogoUrl(product.getBrandLogoUrl());
	        productDTO.setPrice(product.getPrice());
	        productDTO.setUnits(product.getUnits());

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

}

