package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.BookingRequestDTO;
import com.KAMKEAPP.DTOs.BookingResponseDTO;
import com.KAMKEAPP.DTOs.CreateBookingDTO;
import com.KAMKEAPP.DTOs.QuoteRequestDTO;
import com.KAMKEAPP.DTOs.QuoteRequestFullDTO;
import com.KAMKEAPP.DTOs.RequestStatus;
import com.KAMKEAPP.DTOs.ServiceProviderDetailsDTO;
import com.KAMKEAPP.model.Booking;
import com.KAMKEAPP.model.BookingStatus;
import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.Favourite;
import com.KAMKEAPP.model.RatingAndFeedback;
import com.KAMKEAPP.model.RecentView;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.Service;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.repo.BookingRepo;
import com.KAMKEAPP.repo.CustomerRepository;
import com.KAMKEAPP.repo.FavouriteRepository;
import com.KAMKEAPP.repo.QuoteRequestRepository;
import com.KAMKEAPP.repo.RatingAndFeedbackRepository;
import com.KAMKEAPP.repo.RecentViewRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.ServiceRepository;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.FileStorageService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import com.KAMKEAPP.util.FileNameUtils;
import com.KAMKEAPP.util.ServiceAboutValidator;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileAttribute;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(value = { "/api/customer" })
@PreAuthorize(value = "hasAnyAuthority('CUSTOMER', 'ROLE_CUSTOMER', 'SERVICE_PROVIDER', 'ROLE_SERVICE_PROVIDER', 'SELLER', 'ROLE_SELLER', 'ADMIN', 'ROLE_ADMIN')")
public class CustomerController {
    @Value(value = "${upload.directory}")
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
    @Autowired
    private BookingRepo bookingRepository;
    @Autowired
    private QuoteRequestRepository quoteRequestRepository;
    @Autowired
    private RecentViewRepository recentViewRepository;
    @Autowired
    private RatingAndFeedbackRepository ratingAndFeedbackRepository;
    @Autowired
    private FavouriteRepository favouriteRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private SellerRepository sellerRepository;

    @PostMapping(value = { "/saveService" })
    public ResponseEntity<ApiResponse> saveService(@RequestParam(value = "providerFor") String providerFor,
            @RequestParam(value = "experiance") String experiance,
            @RequestParam(value = "qualification") List<String> qualification,
            @RequestParam(value = "spRegMembership") List<String> spRegMembership,
            @RequestParam(value = "providerRange") String providerRange,
            @RequestParam(value = "visitCharge") String visitCharge,
            @RequestParam(value = "skills") List<String> skills,
            @RequestParam(value = "expertise") List<String> expertise,
            @RequestParam(value = "rateList", required = false) MultipartFile rateListImage,
            @RequestParam(value = "serviceImage", required = false) MultipartFile serviceImageFile,
            @RequestParam(value = "serviceProviderId") Long serviceProviderId,
            @RequestParam(value = "about", required = false) String about,
            @RequestParam(value = "linkedin", required = false) String linkedin,
            @RequestParam(value = "instagram", required = false) String instagram,
            @RequestParam(value = "facebook", required = false) String facebook,
            @RequestParam(value = "whatsapp", required = false) String whatsapp) {
        try {
            Path filePath;
            String sanitizedFileName;
            String originalFileName;
            if (!ServiceAboutValidator.isWithinWordLimit(about)) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse("error", "about must not exceed 200 words", null));
            }
            Optional<Service> existingService = this.serviceRepository
                    .findByServiceProviderIdAndProviderFor(serviceProviderId, providerFor);
            if (existingService.isPresent()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ApiResponse("error", "Service already exists for this provider.", null));
            }
            Service service = new Service();
            service.setProviderFor(providerFor);
            service.setExperiance(experiance);
            service.setQualification(qualification);
            service.setSpRegMembership(spRegMembership);
            service.setProviderRange(providerRange);
            service.setVisitCharge(visitCharge);
            service.setSkills(skills);
            service.setExpertise(expertise);
            service.setAbout(about);
            service.setLinkedin(linkedin);
            service.setInstagram(instagram);
            service.setFacebook(facebook);
            service.setWhatsapp(whatsapp);
            if (rateListImage != null && !rateListImage.isEmpty()) {
                originalFileName = rateListImage.getOriginalFilename();
                sanitizedFileName = FileNameUtils.getUniqueFileName(originalFileName, this.uploadDirectory);
                filePath = Paths.get(this.uploadDirectory, sanitizedFileName);
                try {
                    Files.createDirectories(filePath.getParent(), new FileAttribute[0]);
                    Files.write(filePath, rateListImage.getBytes(), new OpenOption[0]);
                    service.setRateList(sanitizedFileName);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (serviceImageFile != null && !serviceImageFile.isEmpty()) {
                originalFileName = serviceImageFile.getOriginalFilename();
                sanitizedFileName = FileNameUtils.getUniqueFileName(originalFileName, this.uploadDirectory);
                filePath = Paths.get(this.uploadDirectory, sanitizedFileName);
                try {
                    Files.createDirectories(filePath.getParent(), new FileAttribute[0]);
                    Files.write(filePath, serviceImageFile.getBytes(), new OpenOption[0]);
                    service.setServiceImage(sanitizedFileName);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            ServiceProvider sp = (ServiceProvider) this.serviceProviderRepository.findById(serviceProviderId)
                    .orElseThrow(() -> new RuntimeException("Service Provider not found"));
            service.setServiceProvider(sp);
            this.serviceRepository.save(service);
            return ResponseEntity.ok(new ApiResponse("success", "Service saved successfully", service));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Failed to save service: " + e.getMessage(), null));
        }
    }

    @DeleteMapping(value = { "/deleteServiceById/{id}" })
    @Transactional
    public ResponseEntity<ApiResponse> deleteService(@PathVariable Long id) {
        Optional optionalService = this.serviceRepository.findById(id);
        if (!optionalService.isPresent()) {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ApiResponse("error", "Service not found with ID: " + id, null));
        }
        try {
            this.bookingRepository.deleteByQuoteRequestServiceId(id);
            this.bookingRepository.deleteByServiceId(id);
            this.quoteRequestRepository.deleteWorkisforByServiceId(id);
            this.quoteRequestRepository.deleteInstallationByServiceId(id);
            this.quoteRequestRepository.deleteRepairingByServiceId(id);
            this.quoteRequestRepository.deleteConsultantByServiceId(id);
            this.quoteRequestRepository.deleteExtraChargesByServiceId(id);
            this.quoteRequestRepository.deleteByServiceId(id);
            this.serviceRepository.deleteById(id);
            return ResponseEntity
                    .ok(new ApiResponse("success", "Service and related data deleted successfully!", null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ApiResponse("error", "Error deleting service: " + e.getMessage(), null));
        }
    }

    @GetMapping(value = { "/getServiceProvidersByProviderFor" })
    public ResponseEntity<ApiResponse> getServiceProviders(@RequestParam String providerFor,
            @RequestParam double latitude, @RequestParam double longitude, @RequestParam(required = false) String skill,
            @RequestParam(required = false) String expertise, @RequestParam(required = false) String certificate,
            @RequestParam(required = false) String sortOption) {
        try {
            List<ServiceProviderDetailsDTO> dtos = this.customerService.getServiceProvidersByProviderFor(providerFor,
                    latitude, longitude, skill, expertise, certificate, sortOption);
            return ResponseEntity.ok(new ApiResponse("success", "Data fetched successfully", dtos));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "An error occurred while fetching data", null));
        }
    }

    @GetMapping(value = { "/getServiceByProviderUsername/{username}" })
    public ResponseEntity<ApiResponse> getServicesByProvider(@PathVariable String username) {
        List<Service> services = this.customerService.getServicesByProviderUsername(username);
        if (services.isEmpty()) {
            return ResponseEntity.status((int) 200)
                    .body(new ApiResponse("SUCCESS", "No services found for provider: " + username, null));
        }
        return ResponseEntity.ok(new ApiResponse("SUCCESS", "Services fetched successfully", services));
    }

    @GetMapping(value = { "/serviceCategories" })
    public ResponseEntity<ApiResponse> getDistinctServiceCategories() {
        try {
            List<String> categories = this.customerService.getDistinctServiceCategories();
            if (categories.isEmpty()) {
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ApiResponse("fail", "No service categories found", null));
            }
            return ResponseEntity.ok(new ApiResponse("success", "Service categories fetched successfully", categories));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Error fetching service categories: " + e.getMessage(), null));
        }
    }

    @GetMapping(value = { "/categories/{serviceCategory}" })
    public ResponseEntity<ApiResponse> getCategoriesByServiceCategory(@PathVariable String serviceCategory) {
        try {
            List<String> categories = this.customerService.getCategoriesByServiceCategory(serviceCategory);
            if (categories.isEmpty()) {
                return ResponseEntity.status(HttpStatus.OK).body(
                        new ApiResponse("fail", "No categories found for serviceCategory: " + serviceCategory, null));
            }
            return ResponseEntity.ok(new ApiResponse("success", "Categories fetched successfully", categories));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Error fetching categories: " + e.getMessage(), null));
        }
    }

    @GetMapping(value = { "/subCategories/{category}" })
    public ResponseEntity<ApiResponse> getSubCategoriesByCategory(@PathVariable String category) {
        try {
            List<String> subCategories = this.customerService.getSubCategoriesByCategory(category);
            if (subCategories.isEmpty()) {
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ApiResponse("success", "No subCategories found for category: " + category, null));
            }
            return ResponseEntity.ok(new ApiResponse("success", "SubCategories fetched successfully", subCategories));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Error fetching subCategories: " + e.getMessage(), null));
        }
    }

    @PostMapping(value = { "/createQuoteRequest" })
    public ResponseEntity<ApiResponse> createRequest(@RequestBody QuoteRequestDTO dto) {
        try {
            QuoteRequestDTO result = this.customerService.createRequest(dto);
            return ResponseEntity.ok(new ApiResponse("success", "Request created successfully", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PutMapping(value = { "/addProviderQuote/{requestId}" })
    public ResponseEntity<ApiResponse> addProviderQuote(@PathVariable Long requestId,
            @RequestBody QuoteRequestDTO dto) {
        try {
            QuoteRequestDTO result = this.customerService.updateProviderQuote(requestId, dto);
            return ResponseEntity.ok(new ApiResponse("success", "Provider quote updated successfully", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PutMapping(value = { "/updateRequestStatus/{requestId}" })
    public ResponseEntity<ApiResponse> updateRequestStatus(@PathVariable Long requestId,
            @RequestParam RequestStatus status) {
        try {
            QuoteRequestDTO result = this.customerService.updateRequestStatus(requestId, status);
            return ResponseEntity.ok(new ApiResponse("success", "Request status updated successfully", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping(value = { "/getRequestsByCustomer/{customerId}" })
    public ResponseEntity<ApiResponse> getRequestsByCustomer(@PathVariable Long customerId,
            @RequestParam(value = "status", required = false) RequestStatus status) {
        try {
            List<QuoteRequestFullDTO> result = status != null
                    ? this.customerService.getRequestsByCustomerAndStatus(customerId, status)
                    : this.customerService.getRequestsByCustomer(customerId);
            return ResponseEntity.ok(new ApiResponse("success", "Customer requests fetched", result));
        } catch (Exception e) {
            return ResponseEntity.ok().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping(value = { "/getRequestsByProvider/{providerId}" })
    public ResponseEntity<ApiResponse> getRequestsByProvider(@PathVariable Long providerId,
            @RequestParam(value = "status", required = false) RequestStatus status) {
        try {
            List<QuoteRequestFullDTO> result = status != null
                    ? this.customerService.getRequestsByProviderAndStatus(providerId, status)
                    : this.customerService.getRequestsByProvider(providerId);
            return ResponseEntity.ok(new ApiResponse("success", "Provider requests fetched", result));
        } catch (Exception e) {
            return ResponseEntity.ok().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping(value = { "/createBooking" })
    public ResponseEntity<ApiResponse> createBooking(@RequestBody BookingRequestDTO dto) {
        try {
            Booking booking = this.customerService.createBooking(dto);
            CreateBookingDTO responseDTO = this.customerService.mapToBookingResponseDTO(booking);
            return ResponseEntity.ok(new ApiResponse("success", "Booking created successfully", responseDTO));
        } catch (RuntimeException e) {
            return ResponseEntity.ok().body(new ApiResponse("error", e.getMessage(), null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse("error", "Something went wrong while creating booking", null));
        }
    }

    @GetMapping(value = { "/getBookingByCustomerId/{customerId}" })
    public ResponseEntity<ApiResponse> getBookingsByCustomerId(@PathVariable Long customerId) {
        try {
            List<BookingResponseDTO> bookings = this.customerService.getBookingsByCustomerId(customerId);
            return ResponseEntity.ok(new ApiResponse("success", "Bookings fetched successfully", bookings));
        } catch (RuntimeException e) {
            return ResponseEntity.ok().body(new ApiResponse("error", e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse("error", "Something went wrong while fetching bookings", null));
        }
    }

    @GetMapping(value = { "/getBookingByProviderId/{providerId}" })
    public ResponseEntity<ApiResponse> getBookingsByProviderId(@PathVariable Long providerId) {
        try {
            List<BookingResponseDTO> bookings = this.customerService.getBookingsByProviderId(providerId);
            return ResponseEntity.ok(new ApiResponse("success", "Bookings fetched successfully", bookings));
        } catch (RuntimeException e) {
            return ResponseEntity.ok().body(new ApiResponse("error", e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse("error", "Something went wrong while fetching bookings", null));
        }
    }

    @PutMapping(value = { "/updateBookingStatusById/{id}" })
    public ResponseEntity<ApiResponse> updateBookingStatus(@PathVariable Long id, @RequestParam BookingStatus status) {
        try {
            Booking updatedBooking = this.customerService.updateBookingStatus(id, status);
            CreateBookingDTO responseDTO = this.customerService.mapToBookingResponseDTO(updatedBooking);
            return ResponseEntity.ok(new ApiResponse("success", "Booking status updated successfully", responseDTO));
        } catch (RuntimeException e) {
            return ResponseEntity.ok().body(new ApiResponse("error", e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse("error", "Something went wrong while updating status", null));
        }
    }

    @PostMapping(value = { "/recent-views/provider/{providerId}" })
    public ResponseEntity<ApiResponse> recordProviderView(@PathVariable Long providerId,
            @RequestParam Long customerId) {
        try {
            Customer customer = this.customerRepository.findById(customerId).orElse(null);
            ServiceProvider provider = this.serviceProviderRepository.findById(providerId).orElse(null);
            if (customer == null || provider == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ApiResponse("error", "Customer or Provider not found", null));
            }
            RecentView existing = this.recentViewRepository.findTopByCustomerIdAndServiceProviderId(customerId,
                    providerId);
            if (existing != null) {
                existing.setViewedAt(LocalDateTime.now());
                this.recentViewRepository.save(existing);
            } else {
                RecentView view = new RecentView();
                view.setCustomer(customer);
                view.setServiceProvider(provider);
                this.recentViewRepository.save(view);
            }
            return ResponseEntity.ok(new ApiResponse("success", "Recent view recorded", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping(value = { "/recent-views/seller/{sellerId}" })
    public ResponseEntity<ApiResponse> recordSellerView(@PathVariable Long sellerId, @RequestParam Long customerId) {
        try {
            Customer customer = this.customerRepository.findById(customerId).orElse(null);
            Seller seller = this.sellerRepository.findById(sellerId).orElse(null);
            if (customer == null || seller == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ApiResponse("error", "Customer or Seller not found", null));
            }
            RecentView existing = this.recentViewRepository.findTopByCustomerIdAndSellerId(customerId, sellerId);
            if (existing != null) {
                existing.setViewedAt(LocalDateTime.now());
                this.recentViewRepository.save(existing);
            } else {
                RecentView view = new RecentView();
                view.setCustomer(customer);
                view.setSeller(seller);
                this.recentViewRepository.save(view);
            }
            return ResponseEntity.ok(new ApiResponse("success", "Recent view recorded", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping(value = { "/recent-views" })
    public ResponseEntity<ApiResponse> getRecentViews(@RequestParam Long customerId) {
        try {
            List<RecentView> views = this.recentViewRepository.findByCustomerIdOrderByViewedAtDesc(customerId);
            return ResponseEntity.ok(new ApiResponse("success", "Recent views fetched", views));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping(value = { "/rating", "/addReview" })
    public ResponseEntity<ApiResponse> submitRating(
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
                ServiceProvider provider = (ServiceProvider) this.serviceProviderRepository.findById(effectiveProviderId)
                        .orElse(null);
                if (provider != null) {
                    review.setServiceProvider(provider);
                }
            }
            if (effectiveSellerId != null) {
                Seller seller = (Seller) this.sellerRepository.findById(effectiveSellerId).orElse(null);
                if (seller != null) {
                    review.setSeller(seller);
                }
            }
            this.ratingAndFeedbackRepository.save(review);
            return ResponseEntity.ok(new ApiResponse("success", "Rating submitted", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping(value = { "/rating/provider/{id}", "/getReviewsByProvider/{id}", "/byProvider/{id}" })
    public ResponseEntity<ApiResponse> getProviderRatings(@PathVariable Long id) {
        try {
            List<RatingAndFeedback> ratings = this.ratingAndFeedbackRepository.findByServiceProviderId(id);
            return ResponseEntity.ok(new ApiResponse("success", "Ratings fetched", ratings));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping(value = { "/rating/seller/{id}", "/getReviewsBySeller/{id}", "/bySeller/{id}" })
    public ResponseEntity<ApiResponse> getSellerRatings(@PathVariable Long id) {
        try {
            List<RatingAndFeedback> ratings = this.ratingAndFeedbackRepository.findBySellerId(id);
            return ResponseEntity.ok(new ApiResponse("success", "Ratings fetched", ratings));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping(value = { "/favourite/toggle" })
    public ResponseEntity<ApiResponse> toggleFavourite(@RequestParam Long customerId,
            @RequestParam(required = false) Long providerId, @RequestParam(required = false) Long sellerId) {
        try {
            Customer customer = this.customerRepository.findById(customerId).orElse(null);
            if (customer == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ApiResponse("error", "Customer not found", null));
            }
            if (providerId != null) {
                Favourite existing = this.favouriteRepository.findTopByCustomerIdAndServiceProviderId(customerId,
                        providerId);
                if (existing != null) {
                    this.favouriteRepository.delete(existing);
                    return ResponseEntity.ok(new ApiResponse("success", "Removed from favourites", null));
                }
                Favourite fav = new Favourite();
                fav.setCustomer(customer);
                ServiceProvider provider = this.serviceProviderRepository.findById(providerId).orElse(null);
                if (provider != null) {
                    fav.setServiceProvider(provider);
                }
                this.favouriteRepository.save(fav);
                return ResponseEntity.ok(new ApiResponse("success", "Added to favourites", null));
            }
            if (sellerId != null) {
                Favourite existing = this.favouriteRepository.findTopByCustomerIdAndSellerId(customerId, sellerId);
                if (existing != null) {
                    this.favouriteRepository.delete(existing);
                    return ResponseEntity.ok(new ApiResponse("success", "Removed from favourites", null));
                }
                Favourite fav = new Favourite();
                fav.setCustomer(customer);
                Seller seller = this.sellerRepository.findById(sellerId).orElse(null);
                if (seller != null) {
                    fav.setSeller(seller);
                }
                this.favouriteRepository.save(fav);
                return ResponseEntity.ok(new ApiResponse("success", "Added to favourites", null));
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse("error", "No provider or seller specified", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping(value = { "/favourites" })
    public ResponseEntity<ApiResponse> getFavourites(@RequestParam Long customerId) {
        try {
            List<Favourite> favourites = this.favouriteRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
            return ResponseEntity.ok(new ApiResponse("success", "Favourites fetched", favourites));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping(value = { "/booking/cancel/{id}" })
    public ResponseEntity<ApiResponse> cancelBookingCustomer(@PathVariable Long id) {
        try {
            Booking updatedBooking = this.customerService.updateBookingStatus(id, BookingStatus.CANCELLED);
            return ResponseEntity.ok(new ApiResponse("success", "Booking cancelled successfully", updatedBooking));
        } catch (RuntimeException e) {
            return ResponseEntity.ok().body(new ApiResponse("error", e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse("error", "Something went wrong while cancelling booking", null));
        }
    }
}
