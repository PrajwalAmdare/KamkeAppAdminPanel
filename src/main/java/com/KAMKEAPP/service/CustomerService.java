package com.KAMKEAPP.service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.KAMKEAPP.DTOs.ServiceProviderDetailsDTO;
import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.repo.CustomerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.ServiceRepository;

@Service
public class CustomerService {
	@Autowired
    private CustomerRepository customerRepository;
	
	@Autowired
	private ServiceProviderRepository serviceProviderRepository;
	
	@Autowired
	private ServiceRepository serviceRepository;

	public void save(Customer customer) {
		customerRepository.save(customer);
		
	}

	public List<Customer> getAllCustomers() {
        return customerRepository.findAllByOrderByCreatedAtDesc();
    }
	
	public Optional<Customer> findById(Long id) {
        return customerRepository.findById(id);
    }

	public Optional<Customer> findByUsername(String username) {
		// TODO Auto-generated method stub
		return customerRepository.findByUsername(username);
	}

	public long count() {
		// TODO Auto-generated method stub
		return customerRepository.count();
	}

	public void deleteCustomer(Long id) {
		if (!customerRepository.existsById(id)) {
            throw new RuntimeException("Customer not found with id: " + id);
        }
        customerRepository.deleteById(id);
		
	}

	public List<ServiceProviderDetailsDTO> getServiceProvidersByProviderFor(String providerFor) {
	    List<com.KAMKEAPP.model.Service> services = serviceRepository.findByProviderFor(providerFor);

	    if (services == null || services.isEmpty()) {
	        System.out.println("No services found for providerFor: " + providerFor);
	        return Collections.emptyList();
	    }

	    return services.stream().map(service -> {
	        ServiceProvider provider = service.getServiceProvider();
	        ServiceProviderDetailsDTO dto = new ServiceProviderDetailsDTO();

	        if (provider != null) {
	        	dto.setId(provider.getId());
	            dto.setUsername(provider.getUsername());
	            dto.setName(provider.getName());
	            dto.setMobileNo(provider.getMobileNo());
	            dto.setEmail(provider.getEmail());
	            dto.setAddress(provider.getAddress());
	            dto.setTypeOfProfession(provider.getTypeOfProfession());
	            dto.setModeOfService(provider.getModeOfService());
	            dto.setTeamOf(provider.getTeamOf());
	            dto.setGender(provider.getGender());
	            dto.setProviderName(provider.getProviderName());
	            dto.setAvailibility(provider.getAvailibility());
	        } else {
	            System.out.println("No ServiceProvider found for service ID: " + service.getId());
	        }

	        // Set service-related fields
	        dto.setProviderFor(service.getProviderFor());
	        dto.setExperiance(service.getExperiance());
	        dto.setQualification(service.getQualification());
	        dto.setSpRegMembership(service.getSpRegMembership());
	        dto.setSkills(service.getSkills());
	        dto.setExpertise(service.getExpertise());
	        dto.setProviderRange(service.getProviderRange());
	        dto.setVisitCharge(service.getVisitCharge());
            dto.setRateList(service.getRateList());
            dto.setLatitude(service.getLatitude());
            dto.setLongitude(service.getLongitude());
	       
	        return dto;
	    }).collect(Collectors.toList());
	}
	
	public List<com.KAMKEAPP.model.Service> getServicesByProviderUsername(String username) {
        return serviceRepository.findByServiceProvider_Username(username);
    }


}
