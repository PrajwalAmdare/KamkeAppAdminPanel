package com.KAMKEAPP.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.KAMKEAPP.DTOs.ServiceProviderDetailsDTO;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.ServiceRepository;

@Service
public class ServiceProviderService {

	@Autowired
	private ServiceProviderRepository serviceProviderRepository;
	
	@Autowired
	private ServiceRepository serviceRepository;
	

	public void save(ServiceProvider serviceProvider) {
		// TODO Auto-generated method stub
		serviceProviderRepository.save(serviceProvider);
	}

	public List<ServiceProvider> getAllServiceProviders() {
		return serviceProviderRepository.findAllByOrderByCreatedAtDesc();
	}

	public List<ServiceProvider> findByFlagOrderByCreatedAtDesc(boolean flag) {
        return serviceProviderRepository.findByFlagOrderByCreatedAtDesc(flag);
    }
	
	 public Optional<ServiceProvider> findById(Long id) {
	        return serviceProviderRepository.findById(id);
	    }

	public Optional<ServiceProvider> findByUsername(String username) {
		// TODO Auto-generated method stub
		return serviceProviderRepository.findByUsername(username);
	}

	public long count() {
		// TODO Auto-generated method stub
		return serviceProviderRepository.count();
	}

	public long countByFlag(boolean b) {
		// TODO Auto-generated method stub
		return serviceProviderRepository.countByFlag(true);
	}

	public void deleteServiceProvider(Long id) {
		// TODO Auto-generated method stub
		if (!serviceProviderRepository.existsById(id)) {
            throw new RuntimeException("Provider not found with id: " + id);
        }
        serviceProviderRepository.deleteById(id);
	}
	
}
