package com.KAMKEAPP.service;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.KAMKEAPP.model.Brand;
import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.ProductInfoTemplate;
import com.KAMKEAPP.repo.BrandRepository;
import com.KAMKEAPP.repo.ManufacturerRepository;
import com.KAMKEAPP.repo.ProductInfoTemplateRepository;

@Service
public class ManufacturerService {
	
	@Autowired
	ManufacturerRepository manufacturerRepository;
	
	@Autowired
	private ProductInfoTemplateRepository productInfoTemplateRepository;
		
	@Autowired
	BrandRepository brandRepository;
	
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
		if(!manufacturerRepository.existsById(id)) {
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
}
