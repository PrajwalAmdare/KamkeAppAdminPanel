package com.KAMKEAPP.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.repo.ManufacturerRepository;

@Service
public class ManufacturerService {
	
	@Autowired
	ManufacturerRepository manufacturerRepository;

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
	
}
