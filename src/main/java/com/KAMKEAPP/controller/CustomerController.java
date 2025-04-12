package com.KAMKEAPP.controller;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.ServiceProviderDetailsDTO;
import com.KAMKEAPP.model.Service;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.ServiceRepository;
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

	@Autowired
	private ServiceProviderRepository serviceProviderRepository;

	@Autowired
	private ServiceRepository serviceRepository;

	@GetMapping("/getApprovedServiceProviders/approved")
	public ResponseEntity<List<ServiceProvider>> getApprovedServiceProviders() {
		return ResponseEntity.ok(serviceProviderService.getServiceProvidersByFlag(true));
	}

	 // ✅ Save Service by Provider Username
    @PostMapping("/saveServiceByProviderUsername")
    public ResponseEntity<ApiResponse> saveService(@RequestBody Service service, @RequestParam("username") String username) {

        Optional<ServiceProvider> optionalProvider = serviceProviderRepository.findByUsername(username);

        if (optionalProvider.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("error", "Service Provider not found with username: " + username, null));
        }

        ServiceProvider provider = optionalProvider.get();

        Optional<Service> existingService = serviceRepository.findByServiceProvider(provider);

        if (existingService.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiResponse("error", "A service is already registered for this provider.", null));
        }

        service.setServiceProvider(provider);
        Service saved = serviceRepository.save(service);

        return ResponseEntity.ok(new ApiResponse("success", "Service saved successfully", saved));
    }

    // ❌ Delete Service by ID
    @DeleteMapping("/deleteServiceById/{id}")
    public ResponseEntity<ApiResponse> deleteService(@PathVariable Long id) {
        Optional<Service> optionalService = serviceRepository.findById(id);
        if (!optionalService.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("error", "Service not found with ID: " + id, null));
        }

        serviceRepository.deleteById(id);
        return ResponseEntity.ok(new ApiResponse("success", "Service deleted successfully.", null));
    }

    @GetMapping("/getServiceProvidersByProviderFor")
    public ResponseEntity<ApiResponse> getServiceProviders(@RequestParam String providerFor) {
        try {
            List<ServiceProviderDetailsDTO> dtos = customerService.getServiceProvidersByProviderFor(providerFor);
            return ResponseEntity.ok(new ApiResponse("success", "Data fetched successfully", dtos));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "An error occurred while fetching data", null));
        }
    }


}
