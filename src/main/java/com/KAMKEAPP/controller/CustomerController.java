package com.KAMKEAPP.controller;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.ServiceProviderDetailsDTO;
import com.KAMKEAPP.model.Service;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.ServiceRepository;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.FileStorageService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import com.KAMKEAPP.util.FileNameUtils;

@RestController
@RequestMapping("/api/customer")
@PreAuthorize("hasAuthority('CUSTOMER')")
public class CustomerController {

	@Value("${upload.directory}")
	private String uploadDirectory;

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



	@PostMapping("/saveService")
	public ResponseEntity<ApiResponse> saveService(
	        @RequestParam("providerFor") String providerFor,
	        @RequestParam("experiance") String experiance,
	        @RequestParam("qualification") String qualification,
	        @RequestParam("spRegMembership") String spRegMembership,
	        @RequestParam("providerRange") String providerRange,
	        @RequestParam("visitCharge") String visitCharge,
	        @RequestParam("skills") List<String> skills,
	        @RequestParam("expertise") List<String> expertise,
	        @RequestParam(value = "rateList", required = false) MultipartFile rateListImage,
	        @RequestParam("serviceProviderId") Long serviceProviderId) {

	    try {
	        // Check if service already exists for this provider
	        Optional<Service> existingService = serviceRepository
	                .findByServiceProviderIdAndProviderFor(serviceProviderId, providerFor);
	        if (existingService.isPresent()) {
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
	                    .body(new ApiResponse("error", "Service already exists for this provider.", null));
	        }

	        // Continue saving logic
	        Service service = new Service();
	        service.setProviderFor(providerFor);
	        service.setExperiance(experiance);
	        service.setQualification(qualification);
	        service.setSpRegMembership(spRegMembership);
	        service.setProviderRange(providerRange);
	        service.setVisitCharge(visitCharge);
	        service.setSkills(skills);
	        service.setExpertise(expertise);

	        // Handle file saving
	        if (rateListImage != null && !rateListImage.isEmpty()) {
	            String originalFileName = rateListImage.getOriginalFilename();
	            String sanitizedFileName = FileNameUtils.getUniqueFileName(originalFileName, uploadDirectory);
	            Path filePath = Paths.get(uploadDirectory, sanitizedFileName);

	            try {
	                Files.createDirectories(filePath.getParent());
	                Files.write(filePath, rateListImage.getBytes());
	                service.setRateList(sanitizedFileName);
	            } catch (IOException e) {
	                e.printStackTrace();
	            }
	        }

	        ServiceProvider sp = serviceProviderRepository.findById(serviceProviderId)
	                .orElseThrow(() -> new RuntimeException("Service Provider not found"));

	        service.setServiceProvider(sp);

	        // ✅ Copy latitude and longitude from provider into service
	        service.setLatitude(sp.getLatitude());
	        service.setLongitude(sp.getLongitude());

	        serviceRepository.save(service);

	        return ResponseEntity.ok(new ApiResponse("success", "Service saved successfully", service));
	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(new ApiResponse("error", "Failed to save service: " + e.getMessage(), null));
	    }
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
	
	 @GetMapping("/getServiceByProviderUsername/{username}")
	    public ResponseEntity<ApiResponse> getServicesByProvider(@PathVariable String username) {
	        List<Service> services = customerService.getServicesByProviderUsername(username);
	        if (services.isEmpty()) {
	            return ResponseEntity
	                    .status(404)
	                    .body(new ApiResponse("FAILURE", "No services found for provider: " + username, null));
	        }

	        return ResponseEntity
	                .ok(new ApiResponse("SUCCESS", "Services fetched successfully", services));
	    }
}
