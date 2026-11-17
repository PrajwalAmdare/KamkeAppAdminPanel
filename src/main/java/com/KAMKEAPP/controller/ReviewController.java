package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.RatingAndFeedback;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.repo.CustomerRepository;
import com.KAMKEAPP.repo.RatingAndFeedbackRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
@PreAuthorize("hasAnyAuthority('CUSTOMER', 'ROLE_CUSTOMER', 'SERVICE_PROVIDER', 'ROLE_SERVICE_PROVIDER', 'SELLER', 'ROLE_SELLER', 'ADMIN', 'ROLE_ADMIN')")
public class ReviewController {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    @Autowired
    private SellerRepository sellerRepository;

    @Autowired
    private RatingAndFeedbackRepository ratingAndFeedbackRepository;

    @PostMapping(value = { "", "/add", "/addReview" })
    public ResponseEntity<ApiResponse> addReview(
            @RequestBody(required = false) Map<String, Object> body,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long providerId,
            @RequestParam(required = false) Long sellerId,
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) String feedback) {
        try {
            Long effectiveCustomerId = customerId;
            Long effectiveProviderId = providerId;
            Long effectiveSellerId = sellerId;
            Integer effectiveRating = rating;
            String effectiveFeedback = feedback;

            if (body != null) {
                if (body.get("customerId") != null) {
                    effectiveCustomerId = Long.valueOf(body.get("customerId").toString());
                }
                if (body.get("providerId") != null) {
                    effectiveProviderId = Long.valueOf(body.get("providerId").toString());
                }
                if (body.get("sellerId") != null) {
                    effectiveSellerId = Long.valueOf(body.get("sellerId").toString());
                }
                if (body.get("rating") != null) {
                    effectiveRating = Integer.valueOf(body.get("rating").toString());
                }
                if (body.get("feedback") != null) {
                    effectiveFeedback = body.get("feedback").toString();
                }
            }

            if (effectiveCustomerId == null || effectiveRating == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ApiResponse("error", "customerId and rating are required", null));
            }

            Customer customer = this.customerRepository.findById(effectiveCustomerId).orElse(null);
            if (customer == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ApiResponse("error", "Customer not found", null));
            }
            RatingAndFeedback review = new RatingAndFeedback();
            review.setCustomer(customer);
            review.setRating(effectiveRating);
            review.setFeedback(effectiveFeedback);
            if (effectiveProviderId != null) {
                ServiceProvider provider = this.serviceProviderRepository.findById(effectiveProviderId).orElse(null);
                if (provider != null) {
                    review.setServiceProvider(provider);
                }
            }
            if (effectiveSellerId != null) {
                Seller seller = this.sellerRepository.findById(effectiveSellerId).orElse(null);
                if (seller != null) {
                    review.setSeller(seller);
                }
            }
            RatingAndFeedback saved = this.ratingAndFeedbackRepository.save(review);
            return ResponseEntity.ok(new ApiResponse("success", "Review submitted successfully", saved));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping(value = { "/byProvider/{id}", "/getReviewsByProvider/{id}", "/provider/{id}" })
    public ResponseEntity<ApiResponse> getReviewsByProvider(@PathVariable Long id) {
        try {
            List<RatingAndFeedback> ratings = this.ratingAndFeedbackRepository.findByServiceProviderId(id);
            return ResponseEntity.ok(new ApiResponse("success", "Reviews fetched successfully", ratings));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping(value = { "/bySeller/{id}", "/getReviewsBySeller/{id}", "/seller/{id}" })
    public ResponseEntity<ApiResponse> getReviewsBySeller(@PathVariable Long id) {
        try {
            List<RatingAndFeedback> ratings = this.ratingAndFeedbackRepository.findBySellerId(id);
            return ResponseEntity.ok(new ApiResponse("success", "Reviews fetched successfully", ratings));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", e.getMessage(), null));
        }
    }
}
