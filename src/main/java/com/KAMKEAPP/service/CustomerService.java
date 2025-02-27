package com.KAMKEAPP.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.repo.CustomerRepository;

@Service
public class CustomerService {
	@Autowired
    private CustomerRepository customerRepository;

	public void save(Customer customer) {
		customerRepository.save(customer);
		
	}
}
