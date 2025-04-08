package com.KAMKEAPP.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.repo.CustomerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;

@Service
public class CustomerService {
	@Autowired
    private CustomerRepository customerRepository;
	
	@Autowired
	private ServiceProviderRepository serviceProviderRepository;

	public void save(Customer customer) {
		customerRepository.save(customer);
		
	}

	public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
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
	
	//Service Provider
	 public List<ServiceProvider> getServiceProvidersByProviderFor(String providerFor) {
	        return serviceProviderRepository.findByProviderFor(providerFor);
	    }
	

}
