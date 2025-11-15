package com.KAMKEAPP.service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.configurationprocessor.json.JSONArray;
import org.springframework.boot.configurationprocessor.json.JSONObject;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.KAMKEAPP.DTOs.BookingRequestDTO;
import com.KAMKEAPP.DTOs.BookingResponseDTO;
import com.KAMKEAPP.DTOs.CreateBookingDTO;
import com.KAMKEAPP.DTOs.QuoteRequestDTO;
import com.KAMKEAPP.DTOs.QuoteRequestFullDTO;
import com.KAMKEAPP.DTOs.QuoteRequestMapper;
import com.KAMKEAPP.DTOs.RequestStatus;
import com.KAMKEAPP.DTOs.ServiceProviderDetailsDTO;
import com.KAMKEAPP.model.Booking;
import com.KAMKEAPP.model.BookingStatus;
import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.QuoteRequest;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.WorkDetail;
import com.KAMKEAPP.repo.BookingRepo;
import com.KAMKEAPP.repo.CustomerRepository;
import com.KAMKEAPP.repo.QuoteRequestRepository;
import com.KAMKEAPP.repo.SellerProductRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.ServiceRepository;

@Service
public class CustomerService {
	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private ServiceProviderRepository serviceProviderRepository;

	@Autowired
	private ServiceRepository serviceRepository;

	@Autowired
	private SellerProductRepository sellerProductRepository;

	@Autowired
	private QuoteRequestRepository quoteRequestRepository;

	@Autowired
	private ServiceProviderRepository providerRepository;

	@Autowired
	private BookingRepo bookingRepository;

	public void save(Customer customer) {
		customerRepository.save(customer);

	}

	public List<Customer> getAllCustomers() {
		return customerRepository.findAllByOrderByCreatedAtDesc();
	}

	public Optional<Customer> findById(Long id) {
		return customerRepository.findById(id);
	}

	public Optional<Customer> findByUsername(String username) {
		// TODO Auto-generated method stub
		return customerRepository.findByUsername(username);
	}

	public long count() {
		// TODO Auto-generated method stub
		return customerRepository.count();
	}

	public void deleteCustomer(Long id) {
		if (!customerRepository.existsById(id)) {
			throw new RuntimeException("Customer not found with id: " + id);
		}
		customerRepository.deleteById(id);

	}

	public List<ServiceProviderDetailsDTO> getServiceProvidersByProviderFor(String providerFor, double userLat,
			double userLon) {
		List<com.KAMKEAPP.model.Service> services = serviceRepository.findByProviderFor(providerFor);

		if (services == null || services.isEmpty()) {
			System.out.println("No services found for providerFor: " + providerFor);
			return Collections.emptyList();
		}

		return services.stream().map(service -> {
			ServiceProviderDetailsDTO dto = new ServiceProviderDetailsDTO();
			ServiceProvider provider = service.getServiceProvider();

			if (provider != null) {
				dto.setId(provider.getId());
				dto.setUsername(provider.getUsername());
				dto.setName(provider.getName());
				dto.setMobileNo(provider.getMobileNo());
				dto.setEmail(provider.getEmail());
				dto.setAddress(provider.getAddress());
				dto.setTypeOfProfession(provider.getTypeOfProfession());
				dto.setModeOfService(provider.getModeOfService());
				dto.setTeamOf(provider.getTeamOf());
				dto.setGender(provider.getGender());
				dto.setProviderName(provider.getProviderName());
				dto.setAvailibility(provider.getAvailibility());
				dto.setLatitude(provider.getLatitude());
				dto.setLongitude(provider.getLongitude());

			}

			// Service-specific details
			dto.setProviderFor(service.getProviderFor());
			dto.setExperiance(service.getExperiance());
			dto.setQualification(service.getQualification());
			dto.setSpRegMembership(service.getSpRegMembership());
			dto.setSkills(service.getSkills());
			dto.setExpertise(service.getExpertise());
			dto.setProviderRange(service.getProviderRange());
			dto.setVisitCharge(service.getVisitCharge());
			dto.setRateList(service.getRateList());
			dto.setServiceId(service.getId());

			// ✅ Calculate distance safely
			double distance = 0.0;
			try {
				if (provider != null && provider.getLatitude() != null && provider.getLongitude() != null) {

					double providerLat = Double.parseDouble(provider.getLatitude());
					double providerLon = Double.parseDouble(provider.getLongitude());

					distance = getDistanceByFormula(userLat, userLon, providerLat, providerLon);
				}
			} catch (Exception ex) {
				distance = 0.0; // fallback
			}
			dto.setDistance(distance);

			return dto;
		})
				// ✅ filter within 25 km
				.filter(dto -> dto.getDistance() > 0 && dto.getDistance() <= 200)
				// ✅ sort by nearest first
				.sorted(Comparator.comparingDouble(ServiceProviderDetailsDTO::getDistance))
				.collect(Collectors.toList());
	}

	// ✅ Distance calculation using Haversine formula (in kilometers)
	public double getDistanceByFormula(double userLat, double userLon, double providerLat, double providerLon) {
		final int R = 6371; // Radius of Earth in km

		double latDistance = Math.toRadians(providerLat - userLat);
		double lonDistance = Math.toRadians(providerLon - userLon);

		double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2) + Math.cos(Math.toRadians(userLat))
				* Math.cos(Math.toRadians(providerLat)) * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

		double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

		return R * c; // distance in kilometers
	}

	public List<com.KAMKEAPP.model.Service> getServicesByProviderUsername(String username) {
		return serviceRepository.findByServiceProvider_Username(username);
	}

	public List<String> getDistinctServiceCategories() {
		return sellerProductRepository.findDistinctServiceCategories();
	}

	public List<String> getCategoriesByServiceCategory(String serviceCategory) {
		return sellerProductRepository.findDistinctCategoriesByServiceCategory(serviceCategory);
	}

	public List<String> getSubCategoriesByCategory(String category) {
		return sellerProductRepository.findDistinctSubCategoriesByCategory(category);
	}

	// ✅ Create a new quote request
	public QuoteRequestDTO createRequest(QuoteRequestDTO dto) {
		Customer customer = customerRepository.findById(dto.getCustomerId())
				.orElseThrow(() -> new RuntimeException("Customer not found"));

		ServiceProvider provider = serviceProviderRepository.findById(dto.getServiceProviderId())
				.orElseThrow(() -> new RuntimeException("Service Provider not found"));

		com.KAMKEAPP.model.Service service = serviceRepository.findById(dto.getServiceId())
				.orElseThrow(() -> new RuntimeException("Service not found"));

		QuoteRequest entity = new QuoteRequest();
		entity.setCustomer(customer);
		entity.setServiceProvider(provider);
		entity.setService(service);
		entity.setWorkIsFor(dto.getWorkIsFor());
		entity.setInstallationWork(dto.getInstallationWork());
		entity.setRepairingOrMaintenanceWork(dto.getRepairingOrMaintenanceWork());
		entity.setConsultantRequiredFor(dto.getConsultantRequiredFor());
		entity.setStatus(RequestStatus.PENDING);

		QuoteRequest saved = quoteRequestRepository.save(entity);

		// Convert back to DTO
		QuoteRequestDTO response = new QuoteRequestDTO();
		response.setId(saved.getId());
		response.setCustomerId(saved.getCustomer().getId());
		response.setServiceProviderId(saved.getServiceProvider().getId());
		response.setServiceId(saved.getService().getId());
		response.setWorkIsFor(saved.getWorkIsFor());
		response.setInstallationWork(saved.getInstallationWork());
		response.setRepairingOrMaintenanceWork(saved.getRepairingOrMaintenanceWork());
		response.setConsultantRequiredFor(saved.getConsultantRequiredFor());
		response.setStatus(saved.getStatus());
		response.setCreatedAt(saved.getCreatedAt());

		return response;
	}

	public QuoteRequestDTO updateProviderQuote(Long requestId, QuoteRequestDTO dto) {
	    QuoteRequest quote = quoteRequestRepository.findById(requestId)
	        .orElseThrow(() -> new RuntimeException("Quote request not found"));

	    // --- Update prices for each section ---
	    if (dto.getWorkIsFor() != null)
	        updateWorkDetails(quote.getWorkIsFor(), dto.getWorkIsFor());

	    if (dto.getInstallationWork() != null)
	        updateWorkDetails(quote.getInstallationWork(), dto.getInstallationWork());

	    if (dto.getRepairingOrMaintenanceWork() != null)
	        updateWorkDetails(quote.getRepairingOrMaintenanceWork(), dto.getRepairingOrMaintenanceWork());

	    if (dto.getConsultantRequiredFor() != null)
	        updateWorkDetails(quote.getConsultantRequiredFor(), dto.getConsultantRequiredFor());

	    if (dto.getExtraCharges() != null && !dto.getExtraCharges().isEmpty()) {
	        quote.setExtraCharges(dto.getExtraCharges());
	    }

	    if (dto.getVisitCharge() != null) {
	        quote.setVisitCharge(dto.getVisitCharge());
	    }

	    // --- Auto-calculate total providerQuotedPrice ---
	    double total = calculateTotalPrice(quote);

	    // Add extra charges, guard against null
	    if (quote.getExtraCharges() != null) {
	        total += sumPrices(quote.getExtraCharges());
	    }

	    // Add visit charge, guard against null
	    Double visitCharge = quote.getVisitCharge();
	    if (visitCharge != null) {
	        total += visitCharge;
	    }

	    quote.setProviderQuotedPrice(total);
	    quote.setStatus(RequestStatus.QUOTED);
	    quote.setUpdatedAt(LocalDateTime.now());

	    QuoteRequest updated = quoteRequestRepository.save(quote);
	    return QuoteRequestMapper.toDTO(updated);
	}


	// ✅ Update request status (ACCEPTED / REJECTED)
	public QuoteRequestDTO updateRequestStatus(Long requestId, RequestStatus status) {
		QuoteRequest request = quoteRequestRepository.findById(requestId)
				.orElseThrow(() -> new IllegalArgumentException("Quote request with ID " + requestId + " not found"));

		request.setStatus(status);
		return QuoteRequestMapper.toDTO(quoteRequestRepository.save(request));
	}

	// ✅ Get all requests by customer
	public List<QuoteRequestFullDTO> getRequestsByCustomer(Long customerId) {
		return quoteRequestRepository.findByCustomerId(customerId).stream()
				.sorted(Comparator.comparing(QuoteRequest::getCreatedAt).reversed()).map(QuoteRequestFullDTO::toDTO)
				.collect(Collectors.toList());
	}
	
	// ✅ Filter by customer + status
		public List<QuoteRequestFullDTO> getRequestsByCustomerAndStatus(Long customerId, RequestStatus status) {
			return quoteRequestRepository.findByCustomerId(customerId).stream().filter(req -> req.getStatus() == status)
					.sorted(Comparator.comparing(QuoteRequest::getCreatedAt).reversed()).map(QuoteRequestFullDTO::toDTO)
					.collect(Collectors.toList());
		}

	// ✅ Get all requests by provider
	public List<QuoteRequestFullDTO> getRequestsByProvider(Long providerId) {
		return quoteRequestRepository.findByServiceProviderId(providerId).stream()
				.sorted(Comparator.comparing(QuoteRequest::getCreatedAt).reversed()).map(QuoteRequestFullDTO::toDTO)
				.collect(Collectors.toList());
	}

	// ✅ Filter by provider + status
	public List<QuoteRequestFullDTO> getRequestsByProviderAndStatus(Long providerId, RequestStatus status) {
		return quoteRequestRepository.findByServiceProviderId(providerId).stream()
				.filter(req -> req.getStatus() == status)
				.sorted(Comparator.comparing(QuoteRequest::getCreatedAt).reversed()).map(QuoteRequestFullDTO::toDTO)
				.collect(Collectors.toList());
	}

	private void updateWorkDetails(List<WorkDetail> existingList, List<WorkDetail> updatedList) {
		if (existingList == null || updatedList == null)
			return;

		for (WorkDetail existing : existingList) {
			updatedList.stream().filter(
					newItem -> newItem.getName() != null && newItem.getName().equalsIgnoreCase(existing.getName()))
					.findFirst().ifPresent(newItem -> {
						if (newItem.getPrice() != null)
							existing.setPrice(newItem.getPrice());
						if (newItem.getUnit() != null)
							existing.setUnit(newItem.getUnit());
					});
		}
	}

	private double calculateTotalPrice(QuoteRequest quote) {
		double total = 0.0;
		total += sumPrices(quote.getWorkIsFor());
		total += sumPrices(quote.getInstallationWork());
		total += sumPrices(quote.getRepairingOrMaintenanceWork());
		total += sumPrices(quote.getConsultantRequiredFor());
		return total;
	}

	private double sumPrices(List<WorkDetail> list) {
		if (list == null)
			return 0.0;
		return list.stream().filter(item -> item.getPrice() != null).mapToDouble(WorkDetail::getPrice).sum();
	}

	public Booking createBooking(BookingRequestDTO dto) {
		Booking booking = new Booking();

		// ✅ Validate and set customer
		Customer customer = customerRepository.findById(dto.getCustomerId())
				.orElseThrow(() -> new RuntimeException("Customer not found"));
		booking.setCustomer(customer);

		// ✅ Validate and set provider
		ServiceProvider provider = providerRepository.findById(dto.getProviderId())
				.orElseThrow(() -> new RuntimeException("Provider not found"));
		booking.setProvider(provider);

		// ✅ Optional quote
		if (dto.getQuoteRequestId() != null) {
			QuoteRequest qr = quoteRequestRepository.findById(dto.getQuoteRequestId())
					.orElseThrow(() -> new RuntimeException("QuoteRequest not found"));
			booking.setQuoteRequest(qr);
		} else {
			booking.setQuoteRequest(null); // explicitly set null if no quote request
		}

		// ✅ Service validation
		com.KAMKEAPP.model.Service service = serviceRepository.findById(dto.getServiceId())
				.orElseThrow(() -> new RuntimeException("Service not found"));
		booking.setService(service);

		// ✅ Basic info
		booking.setServiceDate(dto.getServiceDate());
		booking.setServiceTimeSlot(dto.getServiceTimeSlot());
		booking.setServiceAddress(dto.getServiceAddress());
		booking.setRemarks(dto.getRemarks());

		// ✅ Default status and bookingId
		booking.setStatus(BookingStatus.PENDING);
		booking.setBookingId(generateBookingId());

		// ✅ Calculate distance safely
		double distance = 0.0;
		try {
			if (provider != null && provider.getLatitude() != null && provider.getLongitude() != null && dto.getCustomerlat() != null && dto.getCustomerlog() != null) {

				double providerLat = Double.parseDouble(provider.getLatitude());
				double providerLon = Double.parseDouble(provider.getLongitude());

				distance = getDistanceByFormula(dto.getCustomerlat(), dto.getCustomerlog(), providerLat, providerLon);
			}
		} catch (Exception ex) {
			distance = 0.0; // fallback
		}
		booking.setDistance(distance);

		// ✅ Save booking
		return bookingRepository.save(booking);
	}

	// ✅ Generate unique booking ID
	private String generateBookingId() {
		return "BK" + System.currentTimeMillis();
	}

	// ✅ Map booking entity → DTO
	public CreateBookingDTO mapToBookingResponseDTO(Booking booking) {
		CreateBookingDTO dto = new CreateBookingDTO();
		dto.setBookingId(booking.getBookingId());
		dto.setCustomerName(booking.getCustomer().getName());
		dto.setProviderName(booking.getProvider().getProviderName());
		dto.setServiceName(booking.getService().getProviderFor());
		dto.setServiceDate(booking.getServiceDate());
		dto.setServiceTimeSlot(booking.getServiceTimeSlot());
		dto.setServiceAddress(booking.getServiceAddress());
		dto.setStatus(booking.getStatus().name());
		dto.setRemarks(booking.getRemarks());
		return dto;
	}

	public List<BookingResponseDTO> getBookingsByCustomerId(Long customerId) {
		List<Booking> bookings = bookingRepository.findByCustomerId(customerId);

		if (bookings.isEmpty()) {
			throw new RuntimeException("No bookings found for this customer.");
		}

		return bookings.stream().map(BookingResponseDTO::mapToResponseDTO).collect(Collectors.toList());
	}

	public List<BookingResponseDTO> getBookingsByProviderId(Long providerId) {
		List<Booking> bookings = bookingRepository.findByProviderId(providerId);

		if (bookings.isEmpty()) {
			throw new RuntimeException("No bookings found for this service provider.");
		}

		return bookings.stream().map(BookingResponseDTO::mapToResponseDTO).collect(Collectors.toList());
	}

	public Booking updateBookingStatus(Long id, BookingStatus newStatus) {
		Booking booking = bookingRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Booking not found with ID: " + id));

		booking.setStatus(newStatus);
		bookingRepository.save(booking);

		return booking;
	}

}
