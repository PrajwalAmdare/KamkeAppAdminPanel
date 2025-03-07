package com.KAMKEAPP.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.repo.ServiceProviderRepository;

@Service
public class ServiceProviderService {

	@Autowired
	private ServiceProviderRepository serviceProviderRepository;

	public void save(ServiceProvider serviceProvider) {
		// TODO Auto-generated method stub
		serviceProviderRepository.save(serviceProvider);
	}

	public List<ServiceProvider> getAllServiceProviders() {
		return serviceProviderRepository.findAll();
	}

	public List<ServiceProvider> getServiceProvidersByFlag(boolean flag) {
        return serviceProviderRepository.findByFlag(flag);
    }
	
	 public Optional<ServiceProvider> findById(Long id) {
	        return serviceProviderRepository.findById(id);
	    }

	public Optional<ServiceProvider> findByUsername(String username) {
		// TODO Auto-generated method stub
		return serviceProviderRepository.findByUsername(username);
	}
}
