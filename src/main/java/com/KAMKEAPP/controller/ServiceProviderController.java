package com.KAMKEAPP.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.ServiceProviderStatsDTO;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.ServiceProviderAnalyticsEvent.EventType;
import com.KAMKEAPP.repo.ServiceProviderAnalyticsRepo;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.ServiceRepository;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.FileStorageService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;


@RestController
@RequestMapping("/api/service-provider")
@PreAuthorize("hasAuthority('SERVICE_PROVIDER')")
public class ServiceProviderController {

	@Autowired
    private CustomerService customerService;
    
    @Autowired
    private ManufacturerService manufacturerService;
    
    @Autowired
    private SellerService sellerService;
    
    @Autowired
    private ServiceProviderService serviceProviderService;
    
    @Autowired
    private ServiceProviderRepository serviceProviderRepository;
    
    @Autowired
    private ServiceRepository serviceRepository;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @Autowired ServiceProviderAnalyticsRepo analyticsRepo;
 // Get All Service Providers
    @GetMapping("/getAllServiceProviders")
    public ApiResponse getAllServiceProviders() {
        List<ServiceProvider> providers = serviceProviderService.getAllServiceProviders();
        if (providers != null && !providers.isEmpty()) {
            return new ApiResponse("success", "Service Providers retrieved successfully.", providers);
        } else {
            return new ApiResponse("failure", "No service providers found.", null);
        }
    }
    
    
    @GetMapping("/GetServiceProviderStateByUsername/{username}")
    public ResponseEntity<ServiceProviderStatsDTO> getProviderStats(@PathVariable String username) {
        ServiceProviderStatsDTO stats = serviceProviderService.getStatsForProvider(username);
        return ResponseEntity.ok(stats);
    }
   
    @PostMapping("/PostServiceProviderStateByUsername/{serviceProviderUsername}")
    public ResponseEntity<Void> addAnalyticsEvent(@PathVariable String serviceProviderUsername,
    		@RequestParam  String eventType) {
    	serviceProviderService.createAnalyticsEvent(serviceProviderUsername,eventType);
        return ResponseEntity.ok().build();
    }



    
}

