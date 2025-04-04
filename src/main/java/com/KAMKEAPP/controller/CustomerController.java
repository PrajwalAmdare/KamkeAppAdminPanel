package com.KAMKEAPP.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;

@RestController
@RequestMapping("/api/customer")
@PreAuthorize("hasAuthority('CUSTOMER')")
public class CustomerController {
	
	@Autowired
    private CustomerService customerService;
    
    @Autowired
    private ManufacturerService manufacturerService;
    
    @Autowired
    private SellerService sellerService;
    
    @Autowired
    private ServiceProviderService serviceProviderService;

	@GetMapping("/getApprovedServiceProviders/approved")
    public ResponseEntity<List<ServiceProvider>> getApprovedServiceProviders() {
        return ResponseEntity.ok(serviceProviderService.getServiceProvidersByFlag(true));
    }
	
	
	//ServiceProvider
	
	 @GetMapping("/getServiceProviderByProviderFor")
	    public ResponseEntity<List<ServiceProvider>> getServiceProvidersByProviderFor(String providerFor) {
	        List<ServiceProvider> serviceProviders = customerService.getServiceProvidersByProviderFor(providerFor);
	        return ResponseEntity.ok(serviceProviders);
	    }
}
