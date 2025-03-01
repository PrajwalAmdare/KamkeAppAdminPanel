package com.KAMKEAPP.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminController {
	
	@Autowired
    private CustomerService customerService;
    
    @Autowired
    private ManufacturerService manufacturerService;
    
    @Autowired
    private SellerService sellerService;
    
    @Autowired
    private ServiceProviderService serviceProviderService;

	 // Fetch all Customers
    @GetMapping("/getAllCustomers")
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    // Fetch all Service Providers
    @GetMapping("/getAllServiceProviders")
    public ResponseEntity<List<ServiceProvider>> getAllServiceProviders() {
        return ResponseEntity.ok(serviceProviderService.getAllServiceProviders());
    }

    // Fetch all Sellers
    @GetMapping("/getAllSellers")
    public ResponseEntity<List<Seller>> getAllSellers() {
        return ResponseEntity.ok(sellerService.getAllSellers());
    }

    // Fetch all Manufacturers
    @GetMapping("/getAllManufacturers")
    public ResponseEntity<List<Manufacturer>> getAllManufacturers() {
        return ResponseEntity.ok(manufacturerService.getAllManufacturers());
    }


    // Get all service providers with flag = false
    @GetMapping("/getApprovedServiceProviders/pending")
    public ResponseEntity<List<ServiceProvider>> getPendingServiceProviders() {
        return ResponseEntity.ok(serviceProviderService.getServiceProvidersByFlag(false));
    }
    
}
