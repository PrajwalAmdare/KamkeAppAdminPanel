package com.KAMKEAPP.service;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.KAMKEAPP.model.Brand;
import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.repo.BrandRepository;
import com.KAMKEAPP.repo.ManufacturerRepository;

@Service
public class ManufacturerService {
	
	@Autowired
	ManufacturerRepository manufacturerRepository;
	
	@Autowired
	BrandRepository brandRepository;

	public void save(Manufacturer manufacturer) {
		// TODO Auto-generated method stub
		manufacturerRepository.save(manufacturer);
	}

	public List<Manufacturer> getAllManufacturers() {
        return manufacturerRepository.findAll();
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
    
    public String saveLogoFile(MultipartFile file) throws IOException {
        String uploadDir = "/Users/arpit/downloads"; 
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();

        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        File dest = new File(dir, fileName);
        file.transferTo(dest);

        return "/brand-logos/" + fileName;
    }

}
