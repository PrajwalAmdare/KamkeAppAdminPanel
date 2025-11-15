package com.KAMKEAPP.controller;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.BookingRequestDTO;
import com.KAMKEAPP.DTOs.BookingResponseDTO;
import com.KAMKEAPP.DTOs.CreateBookingDTO;
import com.KAMKEAPP.DTOs.BookingRequestDTO;
import com.KAMKEAPP.DTOs.QuoteRequestDTO;
import com.KAMKEAPP.DTOs.QuoteRequestFullDTO;
import com.KAMKEAPP.DTOs.RequestStatus;
import com.KAMKEAPP.DTOs.ServiceProviderDetailsDTO;
import com.KAMKEAPP.model.Booking;
import com.KAMKEAPP.model.BookingStatus;
import com.KAMKEAPP.model.Service;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.repo.BookingRepo;
import com.KAMKEAPP.repo.QuoteRequestRepository;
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

	@Autowired
	private BookingRepo bookingRepository;

	@Autowired
	private QuoteRequestRepository quoteRequestRepository;

	@PostMapping("/saveService")
	public ResponseEntity<ApiResponse> saveService(@RequestParam("providerFor") String providerFor,
			@RequestParam("experiance") String experiance, @RequestParam("qualification") List<String> qualification,
			@RequestParam("spRegMembership") List<String> spRegMembership,
			@RequestParam("providerRange") String providerRange, @RequestParam("visitCharge") String visitCharge,
			@RequestParam("skills") List<String> skills, @RequestParam("expertise") List<String> expertise,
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
			return ResponseEntity.status(HttpStatus.OK)
					.body(new ApiResponse("error", "Service not found with ID: " + id, null));
		}

		// Step 1: Delete bookings for this provider
		bookingRepository.deleteByProviderId(id);

		// Step 2: Delete quote requests for this provider's services
		quoteRequestRepository.deleteByServiceProviderId(id);
		serviceRepository.deleteById(id);
		return ResponseEntity.ok(new ApiResponse("success", "Service deleted successfully.", null));
	}

	@GetMapping("/getServiceProvidersByProviderFor")
	public ResponseEntity<ApiResponse> getServiceProviders(@RequestParam String providerFor,
			@RequestParam double latitude, @RequestParam double longitude) {

		try {
			List<ServiceProviderDetailsDTO> dtos = customerService.getServiceProvidersByProviderFor(providerFor,
					latitude, longitude);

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
			return ResponseEntity.status(200)
					.body(new ApiResponse("SUCCESS", "No services found for provider: " + username, null));
		}

		return ResponseEntity.ok(new ApiResponse("SUCCESS", "Services fetched successfully", services));
	}

	@GetMapping("/serviceCategories")
	public ResponseEntity<ApiResponse> getDistinctServiceCategories() {
		try {
			List<String> categories = customerService.getDistinctServiceCategories();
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

	@GetMapping("/categories/{serviceCategory}")
	public ResponseEntity<ApiResponse> getCategoriesByServiceCategory(@PathVariable String serviceCategory) {
		try {
			List<String> categories = customerService.getCategoriesByServiceCategory(serviceCategory);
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

	@GetMapping("/subCategories/{category}")
	public ResponseEntity<ApiResponse> getSubCategoriesByCategory(@PathVariable String category) {
		try {
			List<String> subCategories = customerService.getSubCategoriesByCategory(category);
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

	@PostMapping("/createQuoteRequest")
	public ResponseEntity<ApiResponse> createRequest(@RequestBody QuoteRequestDTO dto) {
		try {
			QuoteRequestDTO result = customerService.createRequest(dto);
			return ResponseEntity.ok(new ApiResponse("success", "Request created successfully", result));
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
		}
	}

	@PutMapping("/addProviderQuote/{requestId}")
	public ResponseEntity<ApiResponse> addProviderQuote(@PathVariable Long requestId,
			@RequestBody QuoteRequestDTO dto) {

		try {
			QuoteRequestDTO result = customerService.updateProviderQuote(requestId, dto);
			return ResponseEntity.ok(new ApiResponse("success", "Provider quote updated successfully", result));
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
		}
	}

	@PutMapping("/updateRequestStatus/{requestId}")
	public ResponseEntity<ApiResponse> updateRequestStatus(@PathVariable Long requestId,
			@RequestParam RequestStatus status) {
		try {

			QuoteRequestDTO result = customerService.updateRequestStatus(requestId, status);
			return ResponseEntity.ok(new ApiResponse("success", "Request status updated successfully", result));
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
		}
	}

	@GetMapping("/getRequestsByCustomer/{customerId}")
	public ResponseEntity<ApiResponse> getRequestsByCustomer(@PathVariable Long customerId,
			@RequestParam(value = "status", required = false) RequestStatus status) {
		try {
			List<QuoteRequestFullDTO> result = (status != null)
					? customerService.getRequestsByCustomerAndStatus(customerId, status)
					: customerService.getRequestsByCustomer(customerId);

			return ResponseEntity.ok(new ApiResponse("success", "Customer requests fetched", result));
		} catch (Exception e) {
			return ResponseEntity.ok().body(new ApiResponse("error", e.getMessage(), null));
		}
	}

	@GetMapping("/getRequestsByProvider/{providerId}")
	public ResponseEntity<ApiResponse> getRequestsByProvider(@PathVariable Long providerId,
			@RequestParam(value = "status", required = false) RequestStatus status) {
		try {
			List<QuoteRequestFullDTO> result = (status != null)
					? customerService.getRequestsByProviderAndStatus(providerId, status)
					: customerService.getRequestsByProvider(providerId);

			return ResponseEntity.ok(new ApiResponse("success", "Provider requests fetched", result));
		} catch (Exception e) {
			return ResponseEntity.ok().body(new ApiResponse("error", e.getMessage(), null));
		}
	}

	@PostMapping("/createBooking")
	public ResponseEntity<ApiResponse> createBooking(@RequestBody BookingRequestDTO dto) {
		try {
			Booking booking = customerService.createBooking(dto);
			CreateBookingDTO responseDTO = customerService.mapToBookingResponseDTO(booking);

			return ResponseEntity.ok(new ApiResponse("success", "Booking created successfully", responseDTO));
		} catch (RuntimeException e) {
			return ResponseEntity.ok().body(new ApiResponse("error", e.getMessage(), null));
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.internalServerError()
					.body(new ApiResponse("error", "Something went wrong while creating booking", null));
		}
	}

	@GetMapping("/getBookingByCustomerId/{customerId}")
	public ResponseEntity<ApiResponse> getBookingsByCustomerId(@PathVariable Long customerId) {
		try {
			List<BookingResponseDTO> bookings = customerService.getBookingsByCustomerId(customerId);
			return ResponseEntity.ok(new ApiResponse("success", "Bookings fetched successfully", bookings));
		} catch (RuntimeException e) {
			return ResponseEntity.ok().body(new ApiResponse("error", e.getMessage(), null));
		} catch (Exception e) {
			return ResponseEntity.internalServerError()
					.body(new ApiResponse("error", "Something went wrong while fetching bookings", null));
		}
	}

	@GetMapping("/getBookingByProviderId/{providerId}")
	public ResponseEntity<ApiResponse> getBookingsByProviderId(@PathVariable Long providerId) {
		try {
			List<BookingResponseDTO> bookings = customerService.getBookingsByProviderId(providerId);
			return ResponseEntity.ok(new ApiResponse("success", "Bookings fetched successfully", bookings));
		} catch (RuntimeException e) {
			return ResponseEntity.ok().body(new ApiResponse("error", e.getMessage(), null));
		} catch (Exception e) {
			return ResponseEntity.internalServerError()
					.body(new ApiResponse("error", "Something went wrong while fetching bookings", null));
		}
	}

	@PutMapping("/updateBookingStatusById/{id}")
	public ResponseEntity<ApiResponse> updateBookingStatus(@PathVariable Long id, @RequestParam BookingStatus status) {
		try {
			Booking updatedBooking = customerService.updateBookingStatus(id, status);
			CreateBookingDTO responseDTO = customerService.mapToBookingResponseDTO(updatedBooking);
			return ResponseEntity.ok(new ApiResponse("success", "Booking status updated successfully", responseDTO));
		} catch (RuntimeException e) {
			return ResponseEntity.ok().body(new ApiResponse("error", e.getMessage(), null));
		} catch (Exception e) {
			return ResponseEntity.internalServerError()
					.body(new ApiResponse("error", "Something went wrong while updating status", null));
		}
	}

}
