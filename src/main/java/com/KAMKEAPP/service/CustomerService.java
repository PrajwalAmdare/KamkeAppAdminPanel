package com.KAMKEAPP.service;

import java.util.List;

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

	public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
}
