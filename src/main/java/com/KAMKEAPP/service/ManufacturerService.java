package com.KAMKEAPP.service;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.KAMKEAPP.DTOs.ManufacturerSellerStatsDTO;
import com.KAMKEAPP.model.Brand;
import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.ProductInfoTemplate;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.SellerProduct;
import com.KAMKEAPP.repo.BrandRepository;
import com.KAMKEAPP.repo.ManufacturerRepository;
import com.KAMKEAPP.repo.ProductInfoTemplateRepository;
import com.KAMKEAPP.repo.SellerProductRepository;
import com.KAMKEAPP.repo.SellerRepository;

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
	@Value("${upload.directory}")
	private String uploadDirectory;

	public void save(Manufacturer manufacturer) {
		// TODO Auto-generated method stub
		manufacturerRepository.save(manufacturer);
	}

	public List<Manufacturer> getAllManufacturers() {
		return manufacturerRepository.findAllByOrderByCreatedAtDesc();
	}

	public Optional<Manufacturer> findById(Long id) {
		return manufacturerRepository.findById(id);
	}

	public Optional<Manufacturer> findByUsername(String username) {
		// TODO Auto-generated method stub
		return manufacturerRepository.findByUsername(username);
	}

	public long count() {
		// TODO Auto-generated method stub
		return manufacturerRepository.count();
	}

	public long countByFlag(boolean b) {
		// TODO Auto-generated method stub
		return manufacturerRepository.countByFlag(true);
	}

	public void deleteManufacturer(Long id) {
		if (!manufacturerRepository.existsById(id)) {
			throw new RuntimeException("Manufacturer not found with id: " + id);
		}
		manufacturerRepository.deleteById(id);
	}

	// --- BRAND METHODS ---
	public void saveBrand(Brand brand) {
		brandRepository.save(brand);
	}

	public List<Brand> getAllBrands() {
		return brandRepository.findAll();
	}

	public List<Brand> getBrandsByBrandName(String brandName) {
		return brandRepository.findByBrandName(brandName);
	}

	public List<Brand> getBrandsByUsername(String username) {
		return brandRepository.findByUsername(username);
	}

	@Transactional
	public boolean deleteBrandById(Long brandId) {
		Optional<Brand> brand = brandRepository.findById(brandId);
		if (brand.isPresent()) {
			brandRepository.deleteById(brandId);
			return true;
		}
		return false;
	}

	@Transactional
	public boolean deleteProductById(Long productId) {
		Optional<ProductInfoTemplate> pitr = productInfoTemplateRepository.findById(productId);
		if (pitr.isPresent()) {
			productInfoTemplateRepository.deleteById(productId);
			return true;
		}
		return false;
	}

	public List<Manufacturer> findByFlagOrderByCreatedAtDesc(boolean flag) {
		// TODO Auto-generated method stub
		return manufacturerRepository.findByFlagOrderByCreatedAtDesc(flag);
	}

	public Optional<Brand> getBrandById(Long brandId) {
		// TODO Auto-generated method stub
		return brandRepository.findById(brandId);
	}

	public ManufacturerSellerStatsDTO getManufacturerSellerStats(String manufacturerUsername) {
		Manufacturer manufacturer = manufacturerRepository.findByUsername(manufacturerUsername)
				.orElseThrow(() -> new RuntimeException("Manufacturer not found"));

		long sellerCount = countSellersByManufacturerUsername(manufacturerUsername);
		Map<String, Long> sellerTypeCounts = new HashMap<>();
	    sellerTypeCounts.put("retailer", sellerProductRepository.countSellersByType(manufacturerUsername,"retailer"));
	    sellerTypeCounts.put("wholesaler", sellerProductRepository.countSellersByType(manufacturerUsername,"wholesaler"));
	    sellerTypeCounts.put("dealer", sellerProductRepository.countSellersByType(manufacturerUsername,"dealer"));
	    sellerTypeCounts.put("distributor", sellerProductRepository.countSellersByType(manufacturerUsername,"distributor"));

		String leastSellingArea = findLeastSellingAreaByManufacturer(manufacturerUsername);
		String maxSellingArea = findMaxSellingAreaByManufacturer(manufacturerUsername); // new method

		return new ManufacturerSellerStatsDTO(sellerCount, sellerTypeCounts, leastSellingArea, maxSellingArea);
	}
	
	public long countSellersByType(String manufacturerUsername, String sellerType) {
	    Long count = sellerProductRepository.countSellersByType(manufacturerUsername,sellerType);
	    return (count != null) ? count : 0L;
	}

	public long countSellersByManufacturerUsername(String manufacturerUsername) {
		
		 Long count = sellerProductRepository.countSellersByManufacturer(manufacturerUsername);
		    return (count != null) ? count : 0L;

		/*
		 * // 2. Get all template products of this manufacturer
		 * List<ProductInfoTemplate> templates =
		 * productInfoTemplateRepository.findByUsername(manufacturerUsername); if
		 * (templates == null || templates.isEmpty()) { return 0L; }
		 * 
		 * // 3. Collect modelNumbers (or other unique linking field) List<String>
		 * modelNumbers = templates.stream().map(ProductInfoTemplate::getModelNumber)
		 * .collect(Collectors.toList()); if (modelNumbers.isEmpty()) { return 0L; }
		 * 
		 * // 4. Find all SellerProducts that match these modelNumbers
		 * List<SellerProduct> sellerProducts =
		 * sellerProductRepository.findByModelNumberIn(modelNumbers);
		 * 
		 * if (sellerProducts == null || sellerProducts.isEmpty()) { return 0L; }
		 * 
		 * // 5. Distinct seller IDs return sellerProducts.stream().filter(sp ->
		 * sp.getSeller() != null).map(sp -> sp.getSeller().getId()).distinct()
		 * .count();
		 */
	}


	public String findLeastSellingAreaByManufacturer(String manufacturerUsername) {
		List<Object[]> results = sellerRepository.findAreasWithSellerCountForManufacturer(manufacturerUsername);
		if (results != null && !results.isEmpty()) {
			Object[] first = results.get(0);
			String area = (String) first[0];
			Long sellerCount = (Long) first[1];
			return area + " (sellers: " + sellerCount + ")";
		}
		return "No data";
	}

	public String findMaxSellingAreaByManufacturer(String manufacturerUsername) {
	    List<Object[]> results = sellerRepository.findAreasWithSellerCountForManufacturer(manufacturerUsername);
	    if (results != null && !results.isEmpty()) {
	        Object[] last = results.get(results.size() - 1);
	        String area = (String) last[0];
	        Long sellerCount = (Long) last[1];
	        return area + " (sellers: " + sellerCount + ")";
	    }
	    return "No data";
	}


}
