package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.ServiceConsultantRequest;
import com.KAMKEAPP.model.Service;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.ServiceRepository;
import com.KAMKEAPP.util.ServiceAboutValidator;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/services")
public class ServiceApiController {
    @Autowired
    private ServiceRepository serviceRepository;
    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    @PostMapping("/uploadServiceConsultant")
    @PreAuthorize("hasAuthority('SERVICE_PROVIDER')")
    public ResponseEntity<ApiResponse> uploadServiceConsultant(@RequestBody ServiceConsultantRequest request) {
        if (request.getServiceProviderId() == null || request.getProviderFor() == null || request.getProviderFor().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", "serviceProviderId and providerFor are required", null));
        }
        if (!ServiceAboutValidator.isWithinWordLimit(request.getAbout())) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", "about must not exceed 200 words", null));
        }
        Optional<ServiceProvider> serviceProvider = this.serviceProviderRepository.findById(request.getServiceProviderId());
        if (!serviceProvider.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("error", "Service Provider not found", null));
        }
        if (this.serviceRepository.findByServiceProviderIdAndProviderFor(request.getServiceProviderId(), request.getProviderFor()).isPresent()) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", "Service already exists for this provider.", null));
        }

        Service service = new Service();
        service.setServiceProvider(serviceProvider.get());
        service.setProviderFor(request.getProviderFor());
        service.setExperiance(request.getExperiance());
        service.setProviderRange(request.getProviderRange());
        service.setVisitCharge(request.getVisitCharge());
        service.setRateList(request.getRateList());
        service.setServiceImage(request.getServiceImage());
        service.setSkills(request.getSkills());
        service.setExpertise(request.getExpertise());
        service.setQualification(request.getQualification());
        service.setSpRegMembership(request.getSpRegMembership());
        service.setAbout(request.getAbout());
        service.setLinkedin(request.getLinkedin());
        service.setInstagram(request.getInstagram());
        service.setFacebook(request.getFacebook());
        service.setWhatsapp(request.getWhatsapp());

        Service savedService = this.serviceRepository.save(service);
        return ResponseEntity.ok(new ApiResponse("success", "Service saved successfully", savedService));
    }

    @GetMapping("/getAllServices")
    public ResponseEntity<ApiResponse> getAllServices() {
        List<Service> services = this.serviceRepository.findAll();
        return ResponseEntity.ok(new ApiResponse("success", "Services fetched successfully", services));
    }

    @GetMapping("/getServiceById/{id}")
    public ResponseEntity<ApiResponse> getServiceById(@PathVariable Long id) {
        Optional<Service> service = this.serviceRepository.findById(id);
        if (!service.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("error", "Service not found", null));
        }
        return ResponseEntity.ok(new ApiResponse("success", "Service fetched successfully", service.get()));
    }
}
