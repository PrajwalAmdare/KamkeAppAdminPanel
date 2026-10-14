/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.http.ResponseEntity
 *  org.springframework.security.access.prepost.PreAuthorize
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.ServiceProviderStatsDTO;
import com.KAMKEAPP.model.RatingAndFeedback;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.repo.RatingAndFeedbackRepository;
import com.KAMKEAPP.repo.ServiceProviderAnalyticsRepo;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.ServiceRepository;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.FileStorageService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = { "/api/service-provider" })
@PreAuthorize(value = "hasAnyAuthority('SERVICE_PROVIDER', 'ROLE_SERVICE_PROVIDER')")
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
    private RatingAndFeedbackRepository ratingAndFeedbackRepository;
    @Autowired
    private FileStorageService fileStorageService;
    @Autowired
    ServiceProviderAnalyticsRepo analyticsRepo;

    @GetMapping(value = { "/getAllServiceProviders" })
    public ApiResponse getAllServiceProviders() {
        List<ServiceProvider> providers = this.serviceProviderService.getAllServiceProviders();
        if (providers != null && !providers.isEmpty()) {
            return new ApiResponse("success", "Service Providers retrieved successfully.", providers);
        }
        return new ApiResponse("failure", "No service providers found.", null);
    }

    @GetMapping(value = { "/GetServiceProviderStateByUsername/{username}" })
    public ResponseEntity<ServiceProviderStatsDTO> getProviderStats(@PathVariable String username) {
        ServiceProviderStatsDTO stats = this.serviceProviderService.getStatsForProvider(username);
        return ResponseEntity.ok(stats);
    }

    @PostMapping(value = { "/PostServiceProviderStateByUsername/{serviceProviderUsername}" })
    public ResponseEntity<Void> addAnalyticsEvent(@PathVariable String serviceProviderUsername,
            @RequestParam String eventType) {
        this.serviceProviderService.createAnalyticsEvent(serviceProviderUsername, eventType);
        return ResponseEntity.ok().build();
    }

    @GetMapping(value = { "/myRatings/{id}" })
    public ResponseEntity<ApiResponse> getMyRatings(@PathVariable Long id) {
        try {
            List<RatingAndFeedback> ratings = this.ratingAndFeedbackRepository.findByServiceProviderId(id);
            return ResponseEntity.ok(new ApiResponse("success", "Ratings fetched successfully", ratings));
        } catch (Exception e) {
            return ResponseEntity.status((int) 500)
                    .body(new ApiResponse("error", "Error fetching ratings: " + e.getMessage(), null));
        }
    }
}
