/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.KAMKEAPP.service;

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
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
        this.customerRepository.save(customer);
    }

    public List<Customer> getAllCustomers() {
        return this.customerRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Customer> findById(Long id) {
        return this.customerRepository.findById(id);
    }

    public Optional<Customer> findByUsername(String username) {
        Optional<Customer> first = this.customerRepository.findFirstByUsernameOrderByIdDesc(username);
        return first.isPresent() ? first : this.customerRepository.findByUsername(username);
    }

    public long count() {
        return this.customerRepository.count();
    }

    public void deleteCustomer(Long id) {
        if (!this.customerRepository.existsById(id)) {
            throw new RuntimeException("Customer not found with id: " + id);
        }
        this.customerRepository.deleteById(id);
    }

    public List<ServiceProviderDetailsDTO> getServiceProvidersByProviderFor(String providerFor, double userLat, double userLon, String skill, String expertise, String certificate, String sortOption) {
        List<com.KAMKEAPP.model.Service> services = this.serviceRepository.findByProviderFor(providerFor);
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
                dto.setFacebook(service.getFacebook() != null ? service.getFacebook() : provider.getFacebook());
                dto.setInstagram(service.getInstagram() != null ? service.getInstagram() : provider.getInstagram());
                dto.setLinkedin(service.getLinkedin() != null ? service.getLinkedin() : provider.getLinkedin());
                dto.setWhatsapp(service.getWhatsapp() != null ? service.getWhatsapp() : provider.getWhatsapp());
                dto.setAbout(service.getAbout() != null ? service.getAbout() : provider.getAbout());
            }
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
            double distance = 0.0;
            try {
                if (provider != null && provider.getLatitude() != null && provider.getLongitude() != null) {
                    double providerLat = Double.parseDouble(provider.getLatitude());
                    double providerLon = Double.parseDouble(provider.getLongitude());
                    distance = this.getDistanceByFormula(userLat, userLon, providerLat, providerLon);
                }
            }
            catch (Exception ex) {
                distance = 0.0;
            }
            dto.setDistance(distance);
            return dto;
        }).filter(dto -> dto.getDistance() >= 0.0).filter(dto -> skill == null || skill.isEmpty() || dto.getSkills() != null && dto.getSkills().stream().anyMatch(s -> s.equalsIgnoreCase(skill))).filter(dto -> expertise == null || expertise.isEmpty() || dto.getExpertise() != null && dto.getExpertise().stream().anyMatch(e -> e.equalsIgnoreCase(expertise))).filter(dto -> certificate == null || certificate.isEmpty() || dto.getQualification() != null && dto.getQualification().stream().anyMatch(c -> c.equalsIgnoreCase(certificate))).sorted((dto1, dto2) -> {
            if ("Low to High".equalsIgnoreCase(sortOption)) {
                return Double.compare(dto1.getDistance(), dto2.getDistance());
            }
            if ("High to Low".equalsIgnoreCase(sortOption)) {
                return Double.compare(dto2.getDistance(), dto1.getDistance());
            }
            return Double.compare(dto1.getDistance(), dto2.getDistance());
        }).collect(Collectors.toList());
    }

    public double getDistanceByFormula(double userLat, double userLon, double providerLat, double providerLon) {
        int R = 6371;
        double latDistance = Math.toRadians(providerLat - userLat);
        double lonDistance = Math.toRadians(providerLon - userLon);
        double a = Math.sin(latDistance / 2.0) * Math.sin(latDistance / 2.0) + Math.cos(Math.toRadians(userLat)) * Math.cos(Math.toRadians(providerLat)) * Math.sin(lonDistance / 2.0) * Math.sin(lonDistance / 2.0);
        double c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
        return 6371.0 * c;
    }

    public List<com.KAMKEAPP.model.Service> getServicesByProviderUsername(String username) {
        return this.serviceRepository.findByServiceProvider_Username(username);
    }

    public List<String> getDistinctServiceCategories() {
        return this.sellerProductRepository.findDistinctServiceCategories();
    }

    public List<String> getCategoriesByServiceCategory(String serviceCategory) {
        return this.sellerProductRepository.findDistinctCategoriesByServiceCategory(serviceCategory);
    }

    public List<String> getSubCategoriesByCategory(String category) {
        return this.sellerProductRepository.findDistinctSubCategoriesByCategory(category);
    }

    public QuoteRequestDTO createRequest(QuoteRequestDTO dto) {
        Customer customer = (Customer)this.customerRepository.findById(dto.getCustomerId()).orElseThrow(() -> new RuntimeException("Customer not found"));
        ServiceProvider provider = (ServiceProvider)this.serviceProviderRepository.findById(dto.getServiceProviderId()).orElseThrow(() -> new RuntimeException("Service Provider not found"));
        com.KAMKEAPP.model.Service service = (com.KAMKEAPP.model.Service)this.serviceRepository.findById(dto.getServiceId()).orElseThrow(() -> new RuntimeException("Service not found"));
        QuoteRequest entity = new QuoteRequest();
        entity.setCustomer(customer);
        entity.setServiceProvider(provider);
        entity.setService(service);
        entity.setWorkIsFor(dto.getWorkIsFor());
        entity.setInstallationWork(dto.getInstallationWork());
        entity.setRepairingOrMaintenanceWork(dto.getRepairingOrMaintenanceWork());
        entity.setConsultantRequiredFor(dto.getConsultantRequiredFor());
        entity.setStatus(RequestStatus.PENDING);
        QuoteRequest saved = (QuoteRequest)this.quoteRequestRepository.save(entity);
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
        Double visitCharge;
        QuoteRequest quote = (QuoteRequest)this.quoteRequestRepository.findById(requestId).orElseThrow(() -> new RuntimeException("Quote request not found"));
        if (dto.getWorkIsFor() != null) {
            this.updateWorkDetails(quote.getWorkIsFor(), dto.getWorkIsFor());
        }
        if (dto.getInstallationWork() != null) {
            this.updateWorkDetails(quote.getInstallationWork(), dto.getInstallationWork());
        }
        if (dto.getRepairingOrMaintenanceWork() != null) {
            this.updateWorkDetails(quote.getRepairingOrMaintenanceWork(), dto.getRepairingOrMaintenanceWork());
        }
        if (dto.getConsultantRequiredFor() != null) {
            this.updateWorkDetails(quote.getConsultantRequiredFor(), dto.getConsultantRequiredFor());
        }
        if (dto.getExtraCharges() != null && !dto.getExtraCharges().isEmpty()) {
            quote.setExtraCharges(dto.getExtraCharges());
        }
        if (dto.getVisitCharge() != null) {
            quote.setVisitCharge(dto.getVisitCharge());
        }
        double total = this.calculateTotalPrice(quote);
        if (quote.getExtraCharges() != null) {
            total += this.sumPrices(quote.getExtraCharges());
        }
        if ((visitCharge = quote.getVisitCharge()) != null) {
            total += visitCharge.doubleValue();
        }
        quote.setProviderQuotedPrice(total);
        quote.setStatus(RequestStatus.QUOTED);
        quote.setUpdatedAt(LocalDateTime.now());
        QuoteRequest updated = (QuoteRequest)this.quoteRequestRepository.save(quote);
        return QuoteRequestMapper.toDTO(updated);
    }

    public QuoteRequestDTO updateRequestStatus(Long requestId, RequestStatus status) {
        QuoteRequest request = (QuoteRequest)this.quoteRequestRepository.findById(requestId).orElseThrow(() -> new IllegalArgumentException("Quote request with ID " + requestId + " not found"));
        request.setStatus(status);
        return QuoteRequestMapper.toDTO((QuoteRequest)this.quoteRequestRepository.save(request));
    }

    public List<QuoteRequestFullDTO> getRequestsByCustomer(Long customerId) {
        return this.quoteRequestRepository.findByCustomerId(customerId).stream().sorted(Comparator.comparing(QuoteRequest::getCreatedAt).reversed()).map(QuoteRequestFullDTO::toDTO).collect(Collectors.toList());
    }

    public List<QuoteRequestFullDTO> getRequestsByCustomerAndStatus(Long customerId, RequestStatus status) {
        return this.quoteRequestRepository.findByCustomerId(customerId).stream().filter(req -> req.getStatus() == status).sorted(Comparator.comparing(QuoteRequest::getCreatedAt).reversed()).map(QuoteRequestFullDTO::toDTO).collect(Collectors.toList());
    }

    public List<QuoteRequestFullDTO> getRequestsByProvider(Long providerId) {
        return this.quoteRequestRepository.findByServiceProviderId(providerId).stream().sorted(Comparator.comparing(QuoteRequest::getCreatedAt).reversed()).map(QuoteRequestFullDTO::toDTO).collect(Collectors.toList());
    }

    public List<QuoteRequestFullDTO> getRequestsByProviderAndStatus(Long providerId, RequestStatus status) {
        return this.quoteRequestRepository.findByServiceProviderId(providerId).stream().filter(req -> req.getStatus() == status).sorted(Comparator.comparing(QuoteRequest::getCreatedAt).reversed()).map(QuoteRequestFullDTO::toDTO).collect(Collectors.toList());
    }

    private void updateWorkDetails(List<WorkDetail> existingList, List<WorkDetail> updatedList) {
        if (existingList == null || updatedList == null) {
            return;
        }
        for (WorkDetail existing : existingList) {
            updatedList.stream().filter(newItem -> newItem.getName() != null && newItem.getName().equalsIgnoreCase(existing.getName())).findFirst().ifPresent(newItem -> {
                if (newItem.getPrice() != null) {
                    existing.setPrice(newItem.getPrice());
                }
                if (newItem.getUnit() != null) {
                    existing.setUnit(newItem.getUnit());
                }
            });
        }
    }

    private double calculateTotalPrice(QuoteRequest quote) {
        double total = 0.0;
        total += this.sumPrices(quote.getWorkIsFor());
        total += this.sumPrices(quote.getInstallationWork());
        total += this.sumPrices(quote.getRepairingOrMaintenanceWork());
        return total += this.sumPrices(quote.getConsultantRequiredFor());
    }

    private double sumPrices(List<WorkDetail> list) {
        if (list == null) {
            return 0.0;
        }
        return list.stream().filter(item -> item.getPrice() != null).mapToDouble(WorkDetail::getPrice).sum();
    }

    public Booking createBooking(BookingRequestDTO dto) {
        Booking booking = new Booking();
        Customer customer = (Customer)this.customerRepository.findById(dto.getCustomerId()).orElseThrow(() -> new RuntimeException("Customer not found"));
        booking.setCustomer(customer);
        ServiceProvider provider = (ServiceProvider)this.providerRepository.findById(dto.getProviderId()).orElseThrow(() -> new RuntimeException("Provider not found"));
        booking.setProvider(provider);
        if (dto.getQuoteRequestId() != null) {
            QuoteRequest qr = (QuoteRequest)this.quoteRequestRepository.findById(dto.getQuoteRequestId()).orElseThrow(() -> new RuntimeException("QuoteRequest not found"));
            booking.setQuoteRequest(qr);
        } else {
            booking.setQuoteRequest(null);
        }
        com.KAMKEAPP.model.Service service = (com.KAMKEAPP.model.Service)this.serviceRepository.findById(dto.getServiceId()).orElseThrow(() -> new RuntimeException("Service not found"));
        booking.setService(service);
        booking.setServiceDate(dto.getServiceDate());
        booking.setServiceTimeSlot(dto.getServiceTimeSlot());
        booking.setServiceAddress(dto.getServiceAddress());
        booking.setRemarks(dto.getRemarks());
        booking.setStatus(BookingStatus.PENDING);
        booking.setBookingId(this.generateBookingId());
        double distance = 0.0;
        try {
            if (provider != null && provider.getLatitude() != null && provider.getLongitude() != null && dto.getCustomerlat() != null && dto.getCustomerlog() != null) {
                double providerLat = Double.parseDouble(provider.getLatitude());
                double providerLon = Double.parseDouble(provider.getLongitude());
                distance = this.getDistanceByFormula(dto.getCustomerlat(), dto.getCustomerlog(), providerLat, providerLon);
            }
        }
        catch (Exception ex) {
            distance = 0.0;
        }
        booking.setDistance(distance);
        return (Booking)this.bookingRepository.save(booking);
    }

    private String generateBookingId() {
        return "BK" + System.currentTimeMillis();
    }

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
        List<Booking> bookings = this.bookingRepository.findByCustomerId(customerId);
        if (bookings.isEmpty()) {
            throw new RuntimeException("No bookings found for this customer.");
        }
        return bookings.stream().map(BookingResponseDTO::mapToResponseDTO).collect(Collectors.toList());
    }

    public List<BookingResponseDTO> getBookingsByProviderId(Long providerId) {
        List<Booking> bookings = this.bookingRepository.findByProviderId(providerId);
        if (bookings.isEmpty()) {
            throw new RuntimeException("No bookings found for this service provider.");
        }
        return bookings.stream().map(BookingResponseDTO::mapToResponseDTO).collect(Collectors.toList());
    }

    public Booking updateBookingStatus(Long id, BookingStatus newStatus) {
        Booking booking = (Booking)this.bookingRepository.findById(id).orElseThrow(() -> new RuntimeException("Booking not found with ID: " + id));
        booking.setStatus(newStatus);
        this.bookingRepository.save(booking);
        return booking;
    }
}
