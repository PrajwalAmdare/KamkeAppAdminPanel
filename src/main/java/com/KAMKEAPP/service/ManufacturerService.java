/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.transaction.Transactional
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.stereotype.Service
 */
package com.KAMKEAPP.service;

import com.KAMKEAPP.DTOs.ManufacturerSellerStatsDTO;
import com.KAMKEAPP.model.Brand;
import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.repo.BrandRepository;
import com.KAMKEAPP.repo.ManufacturerRepository;
import com.KAMKEAPP.repo.ProductInfoTemplateRepository;
import com.KAMKEAPP.repo.SellerProductRepository;
import com.KAMKEAPP.repo.SellerRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import javax.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ManufacturerService {
    @Autowired
    ManufacturerRepository manufacturerRepository;
    @Autowired
    private ProductInfoTemplateRepository productInfoTemplateRepository;
    @Autowired
    BrandRepository brandRepository;
    @Autowired
    private SellerProductRepository sellerProductRepository;
    @Autowired
    private SellerRepository sellerRepository;
    @Value(value="${upload.directory}")
    private String uploadDirectory;

    public void save(Manufacturer manufacturer) {
        this.manufacturerRepository.save(manufacturer);
    }

    public List<Manufacturer> getAllManufacturers() {
        return this.manufacturerRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Manufacturer> findById(Long id) {
        return this.manufacturerRepository.findById(id);
    }

    public Optional<Manufacturer> findByUsername(String username) {
        Optional<Manufacturer> first = this.manufacturerRepository.findFirstByUsernameOrderByIdDesc(username);
        return first.isPresent() ? first : this.manufacturerRepository.findByUsername(username);
    }

    public long count() {
        return this.manufacturerRepository.count();
    }

    public long countByFlag(boolean b) {
        return this.manufacturerRepository.countByFlag(true);
    }

    public void deleteManufacturer(Long id) {
        if (!this.manufacturerRepository.existsById(id)) {
            throw new RuntimeException("Manufacturer not found with id: " + id);
        }
        this.manufacturerRepository.deleteById(id);
    }

    public void saveBrand(Brand brand) {
        this.brandRepository.save(brand);
    }

    public List<Brand> getAllBrands() {
        return this.brandRepository.findAll();
    }

    public List<Brand> getBrandsByBrandName(String brandName) {
        return this.brandRepository.findByBrandName(brandName);
    }

    public List<Brand> getBrandsByUsername(String username) {
        return this.brandRepository.findByUsername(username);
    }

    @Transactional
    public boolean deleteBrandById(Long brandId) {
        Optional brand = this.brandRepository.findById(brandId);
        if (brand.isPresent()) {
            String brandName = ((Brand)brand.get()).getBrandName();
            this.productInfoTemplateRepository.deleteByBrandNameIgnoreCase(brandName);
            this.sellerProductRepository.deleteByBrandNameIgnoreCase(brandName);
            this.brandRepository.deleteById(brandId);
            return true;
        }
        return false;
    }

    @Transactional
    public boolean deleteProductById(Long productId) {
        Optional pitr = this.productInfoTemplateRepository.findById(productId);
        if (pitr.isPresent()) {
            this.productInfoTemplateRepository.deleteById(productId);
            return true;
        }
        return false;
    }

    public List<Manufacturer> findByFlagOrderByCreatedAtDesc(boolean flag) {
        return this.manufacturerRepository.findByFlagOrderByCreatedAtDesc(flag);
    }

    public Optional<Brand> getBrandById(Long brandId) {
        return this.brandRepository.findById(brandId);
    }

    public ManufacturerSellerStatsDTO getManufacturerSellerStats(String manufacturerUsername) {
        Manufacturer manufacturer = findByUsername(manufacturerUsername).orElseThrow(() -> new RuntimeException("Manufacturer not found"));
        long sellerCount = this.countSellersByManufacturerUsername(manufacturerUsername);
        HashMap<String, Long> sellerTypeCounts = new HashMap<String, Long>();
        sellerTypeCounts.put("retailer", this.sellerProductRepository.countSellersByType(manufacturerUsername, "retailer"));
        sellerTypeCounts.put("wholesaler", this.sellerProductRepository.countSellersByType(manufacturerUsername, "wholesaler"));
        sellerTypeCounts.put("dealer", this.sellerProductRepository.countSellersByType(manufacturerUsername, "dealer"));
        sellerTypeCounts.put("distributor", this.sellerProductRepository.countSellersByType(manufacturerUsername, "distributor"));
        String leastSellingArea = this.findLeastSellingAreaByManufacturer(manufacturerUsername);
        String maxSellingArea = this.findMaxSellingAreaByManufacturer(manufacturerUsername);
        return new ManufacturerSellerStatsDTO(sellerCount, sellerTypeCounts, leastSellingArea, maxSellingArea);
    }

    public long countSellersByType(String manufacturerUsername, String sellerType) {
        Long count = this.sellerProductRepository.countSellersByType(manufacturerUsername, sellerType);
        return count != null ? count : 0L;
    }

    public long countSellersByManufacturerUsername(String manufacturerUsername) {
        Long count = this.sellerProductRepository.countSellersByManufacturer(manufacturerUsername);
        return count != null ? count : 0L;
    }

    public String findLeastSellingAreaByManufacturer(String manufacturerUsername) {
        List<Object[]> results = this.sellerRepository.findAreasWithSellerCountForManufacturer(manufacturerUsername);
        if (results != null && !results.isEmpty()) {
            Object[] first = results.get(0);
            String area = (String)first[0];
            Long sellerCount = (Long)first[1];
            return area + " (sellers: " + sellerCount + ")";
        }
        return "No data";
    }

    public String findMaxSellingAreaByManufacturer(String manufacturerUsername) {
        List<Object[]> results = this.sellerRepository.findAreasWithSellerCountForManufacturer(manufacturerUsername);
        if (results != null && !results.isEmpty()) {
            Object[] last = results.get(results.size() - 1);
            String area = (String)last[0];
            Long sellerCount = (Long)last[1];
            return area + " (sellers: " + sellerCount + ")";
        }
        return "No data";
    }
}

