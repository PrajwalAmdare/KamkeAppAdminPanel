package com.KAMKEAPP.service;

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
}
