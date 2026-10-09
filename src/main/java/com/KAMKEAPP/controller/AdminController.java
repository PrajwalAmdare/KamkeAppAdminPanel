/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.servlet.http.HttpServletRequest
 *  javax.transaction.Transactional
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.ResponseEntity
 *  org.springframework.security.access.prepost.PreAuthorize
 *  org.springframework.web.bind.annotation.DeleteMapping
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 *  org.springframework.web.multipart.MultipartFile
 */
package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.ConsultancyDTO;
import com.KAMKEAPP.DTOs.ExpertiseDTO;
import com.KAMKEAPP.DTOs.InstallationWorkDTO;
import com.KAMKEAPP.DTOs.MembershipDTO;
import com.KAMKEAPP.DTOs.RepairingWorkDTO;
import com.KAMKEAPP.DTOs.SkillsDTO;
import com.KAMKEAPP.DTOs.TypeOfProfessionDTO;
import com.KAMKEAPP.DTOs.WorkIsForDTO;
import com.KAMKEAPP.model.Banner;
import com.KAMKEAPP.model.Consultancy;
import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.Expertise;
import com.KAMKEAPP.model.InstallationWork;
import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.MemberShip;
import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.Qualification;
import com.KAMKEAPP.model.RepairingWork;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.SellerType;
import com.KAMKEAPP.model.Service;
import com.KAMKEAPP.model.ServiceOrConsultantFor;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.Skills;
import com.KAMKEAPP.model.TypeOfProfession;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.WithdrawalRequest;
import com.KAMKEAPP.model.WorkIsFor;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.repo.BookingRepo;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.ProductInfoTemplateRepository;
import com.KAMKEAPP.repo.QuoteRequestRepository;
import com.KAMKEAPP.repo.SellerAnalyticsEventRepository;
import com.KAMKEAPP.repo.SellerProductRepository;
import com.KAMKEAPP.repo.ServiceProviderAnalyticsRepo;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.ServiceRepository;
import com.KAMKEAPP.repo.TypeOfProfessionRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.BrandRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.repo.WithdrawalRequestRepository;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.AdminNotificationService;
import com.KAMKEAPP.service.FileStorageService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import com.KAMKEAPP.service.UserService;
import com.KAMKEAPP.util.FileStorageException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(value={"/api/admin"})
@PreAuthorize(value="hasAuthority('ADMIN')")
public class AdminController {
    @Autowired
    private CustomerService customerService;
    @Autowired
    private ManufacturerService manufacturerService;
    @Autowired
    private SellerService sellerService;
    @Autowired
    private ServiceProviderService serviceProviderService;
    @Autowired
    private UserService userService;
    @Autowired
    private TypeOfProfessionRepository typeOfProfessionRepository;
    @Autowired
    private MembershipPlanRepository planRepo;
    @Autowired
    private SellerProductRepository sellerProductRepository;
    @Autowired
    private ServiceProviderRepository serviceProviderRepository;
    @Autowired
    private ProductInfoTemplateRepository productInfoTemplateRepository;
    @Autowired
    private ServiceRepository serviceRepository;
    @Autowired
    private BookingRepo bookingRepository;
    @Autowired
    private QuoteRequestRepository quoteRequestRepository;
    @Autowired
    private SellerAnalyticsEventRepository sellerAnalyticsEventRepository;
    @Autowired
    private ServiceProviderAnalyticsRepo serviceProviderAnalyticsEventRepository;
    @Autowired
    FileStorageService fileStorageService;
    @Autowired
    private WithdrawalRequestRepository withdrawalRequestRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserMembershipRepository userMembershipRepository;
    @Autowired
    private AdminNotificationService adminNotificationService;
    @Autowired
    private BrandRepository brandRepository;

    @GetMapping(value={"/getAllWithdrawalRequests"})
    public ResponseEntity<ApiResponse> getAllWithdrawalRequests() {
        try {
            List requests = this.withdrawalRequestRepository.findAll();
            return ResponseEntity.ok(new ApiResponse("success", "Withdrawal requests retrieved successfully", requests));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to retrieve withdrawal requests: " + e.getMessage(), null));
        }
    }

    @PostMapping(value={"/updateWithdrawalRequestStatus"})
    public ResponseEntity<ApiResponse> updateWithdrawalRequestStatus(@RequestParam Long id, @RequestParam String status) {
        try {
            Optional reqOpt = this.withdrawalRequestRepository.findById(id);
            if (reqOpt.isPresent()) {
                Optional<User> userOpt;
                WithdrawalRequest request = (WithdrawalRequest)reqOpt.get();
                if ("REJECTED".equalsIgnoreCase(status) && !"REJECTED".equalsIgnoreCase(request.getStatus()) && (userOpt = this.userService.findById(request.getUserId())).isPresent()) {
                    User user = userOpt.get();
                    user.setWalletBalance(user.getWalletBalance() + request.getAmount());
                    this.userService.save(user);
                }
                request.setStatus(status.toUpperCase());
                this.withdrawalRequestRepository.save(request);
                return ResponseEntity.ok(new ApiResponse("success", "Withdrawal request status updated to " + status, request));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("error", "Withdrawal request not found", null));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to update withdrawal request: " + e.getMessage(), null));
        }
    }

    @GetMapping(value={"/getAllMembershipPlansByPlanFor"})
    public ResponseEntity<List<MembershipPlan>> getPlans(@RequestParam(required=false) String planFor) {
        if (planFor == null || planFor.trim().isEmpty()) {
            return ResponseEntity.ok(this.planRepo.findAll());
        }
        List<MembershipPlan> plans = this.planRepo.findAll().stream()
                .filter(plan -> planFor.equalsIgnoreCase(plan.getPlanFor())
                        || "ALL".equalsIgnoreCase(plan.getPlanFor()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(plans);
    }

    @GetMapping(value={"/getAllMembershipPlans"})
    public ApiResponse getAllPlans() {
        List<MembershipPlan> plans = this.userService.getAllPlans();
        return plans != null && !plans.isEmpty() ? new ApiResponse("success", "Membership plans retrieved successfully.", plans) : new ApiResponse("failure", "No membership plans found.", null);
    }

    @PostMapping(value={"/saveOrUpdateMembershipPlan"})
    public ApiResponse saveOrUpdatePlan(@RequestBody MembershipPlan plan) {
        if (plan.getId() == null) {
            this.userService.savePlan(plan);
            return new ApiResponse("success", "Membership plan saved successfully.", null);
        }
        this.userService.updatePlan(plan.getId(), plan);
        return new ApiResponse("success", "Membership plan updated successfully.", null);
    }

    @GetMapping(value={"/getMembershipPlanById/{id}"})
    public ApiResponse getMembershipPlanById(@PathVariable Long id) {
        MembershipPlan plan = this.userService.getPlanById(id);
        return plan != null ? new ApiResponse("success", "Membership plan retrieved successfully.", plan) : new ApiResponse("failure", "Membership plan not found.", null);
    }

    @DeleteMapping(value={"/deleteMembershipPlanById/{id}"})
    public ResponseEntity<ApiResponse> deletePlan(@PathVariable Long id) {
        try {
            boolean deleted = this.userService.deletePlan(id);
            if (!deleted) {
                return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Membership plan not found.", null));
            }
            return ResponseEntity.ok(new ApiResponse("success", "Membership plan deleted successfully.", null));
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to delete membership plan: " + e.getMessage(), null));
        }
    }

    @DeleteMapping(value={"/deleteSeller/{id}"})
    @Transactional
    public ResponseEntity<ApiResponse> deleteSeller(@PathVariable Long id) {
        Optional<Seller> sellerOpt = this.sellerService.findById(id);
        if (!sellerOpt.isPresent()) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Seller not found!", null));
        }
        try {
            this.sellerAnalyticsEventRepository.deleteBySellerId(id);
            this.sellerAnalyticsEventRepository.deleteByProductSellerId(id);
            this.sellerProductRepository.deleteBySellerId(id);
            this.sellerService.deleteSeller(id);
            this.userService.deleteByUsernameAndRole(sellerOpt.get().getUsername(), Role.SELLER);
            return ResponseEntity.ok(new ApiResponse("success", "Seller and related data deleted successfully!", null));
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Error deleting seller: " + e.getMessage(), null));
        }
    }

    @DeleteMapping(value={"/deleteManufacturer/{id}"})
    @Transactional
    public ResponseEntity<ApiResponse> deleteManufacturer(@PathVariable Long id) {
        Optional<Manufacturer> mfgOpt = this.manufacturerService.findById(id);
        if (!mfgOpt.isPresent()) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Manufacturer not found!", null));
        }
        try {
            Manufacturer mfg = mfgOpt.get();
            this.productInfoTemplateRepository.deleteByUsername(mfg.getUsername());
            this.manufacturerService.deleteManufacturer(id);
            this.userService.deleteByUsernameAndRole(mfg.getUsername(), Role.MANUFACTURER);
            return ResponseEntity.ok(new ApiResponse("success", "Manufacturer and related data deleted successfully!", null));
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Error deleting manufacturer: " + e.getMessage(), null));
        }
    }

    @DeleteMapping(value={"/deleteCustomer/{id}"})
    @Transactional
    public ResponseEntity<ApiResponse> deleteCustomer(@PathVariable Long id) {
        Optional<Customer> customerOpt = this.customerService.findById(id);
        if (!customerOpt.isPresent()) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Customer not found!", null));
        }
        try {
            Customer customer = customerOpt.get();
            this.bookingRepository.deleteByCustomerId(id);
            this.quoteRequestRepository.deleteByCustomerId(id);
            this.customerService.deleteCustomer(id);
            this.userService.deleteByUsernameAndRole(customer.getUsername(), Role.CUSTOMER);
            return ResponseEntity.ok(new ApiResponse("success", "Customer deleted successfully!", null));
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Error deleting customer: " + e.getMessage(), null));
        }
    }

    @Transactional
    @DeleteMapping(value={"/deleteProvider/{id}"})
    public ResponseEntity<ApiResponse> deleteProvider(@PathVariable Long id) {
        Optional<ServiceProvider> providerOpt = this.serviceProviderService.findById(id);
        if (!providerOpt.isPresent()) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Provider not found!", null));
        }
        try {
            ServiceProvider provider = providerOpt.get();
            this.serviceProviderAnalyticsEventRepository.deleteByServiceProviderId(id);
            this.bookingRepository.deleteByProviderId(id);
            this.quoteRequestRepository.deleteByServiceProviderId(id);
            this.serviceRepository.deleteByServiceProviderId(id);
            this.serviceProviderService.deleteServiceProvider(id);
            this.userService.deleteByUsernameAndRole(provider.getUsername(), Role.SERVICE_PROVIDER);
            return ResponseEntity.ok(new ApiResponse("success", "Provider and related data deleted successfully!", null));
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Error deleting provider: " + e.getMessage(), null));
        }
    }

    @DeleteMapping(value={"/deleteUser/{id}"})
    @Transactional
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable Long id) {
        Optional<User> userOpt = this.userService.findById(id);
        if (!userOpt.isPresent()) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "User not found!", null));
        }
        try {
            this.userService.deleteUser(id);
            return ResponseEntity.ok(new ApiResponse("success", "User deleted successfully!", null));
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Error deleting User: " + e.getMessage(), null));
        }
    }

    @GetMapping(value={"/getAllCustomers"})
    public ApiResponse getAllCustomers() {
        List<Customer> customers = this.customerService.getAllCustomers();
        if (customers != null && !customers.isEmpty()) {
            return new ApiResponse("success", "Customers retrieved successfully.", customers);
        }
        return new ApiResponse("failure", "No customers found.", null);
    }

    @GetMapping(value={"/getAllServiceProviders"})
    public ApiResponse getAllServiceProviders() {
        List<ServiceProvider> providers = this.serviceProviderService.getAllServiceProviders();
        if (providers != null && !providers.isEmpty()) {
            List mappedProviders = providers.stream().map(this::convertToMap).collect(Collectors.toList());
            return new ApiResponse("success", "Service providers retrieved successfully.", mappedProviders);
        }
        return new ApiResponse("failure", "No service providers found.", null);
    }

    @GetMapping(value={"/getAllSellers"})
    public ApiResponse getAllSellers() {
        List<Seller> sellers = this.sellerService.getAllSellers();
        if (sellers != null && !sellers.isEmpty()) {
            return new ApiResponse("success", "Sellers retrieved successfully.", sellers);
        }
        return new ApiResponse("failure", "No sellers found.", null);
    }

    @GetMapping(value={"/getAllManufacturers"})
    public ApiResponse getAllManufacturers() {
        List<Manufacturer> manufacturers = this.manufacturerService.getAllManufacturers();
        if (manufacturers != null && !manufacturers.isEmpty()) {
            return new ApiResponse("success", "Manufacturers retrieved successfully.", manufacturers);
        }
        return new ApiResponse("failure", "No manufacturers found.", null);
    }

    @GetMapping(value={"/getVerifiedSellers"})
    public ResponseEntity<ApiResponse> getVerifiedSellers() {
        List<Seller> verifiedSellers = this.sellerService.findByFlagOrderByCreatedAtDesc(true);
        return verifiedSellers != null && !verifiedSellers.isEmpty() ? ResponseEntity.ok(new ApiResponse("success", "Verified sellers retrieved successfully.", verifiedSellers)) : ResponseEntity.ok(new ApiResponse("failure", "No verified sellers found.", null));
    }

    @GetMapping(value={"/getUnverifiedSellers"})
    public ResponseEntity<ApiResponse> getUnverifiedSellers() {
        List<Seller> unverifiedSellers = this.sellerService.findByFlagOrderByCreatedAtDesc(false);
        return unverifiedSellers != null && !unverifiedSellers.isEmpty() ? ResponseEntity.ok(new ApiResponse("success", "Unverified sellers retrieved successfully.", unverifiedSellers)) : ResponseEntity.ok(new ApiResponse("failure", "No unverified sellers found.", null));
    }

    @GetMapping(value={"/getVerifiedManufacturers"})
    public ResponseEntity<ApiResponse> getVerifiedManufacturers() {
        List<Manufacturer> verifiedManufacturers = this.manufacturerService.findByFlagOrderByCreatedAtDesc(true);
        return verifiedManufacturers != null && !verifiedManufacturers.isEmpty() ? ResponseEntity.ok(new ApiResponse("success", "Verified manufacturers retrieved successfully.", verifiedManufacturers)) : ResponseEntity.ok(new ApiResponse("failure", "No verified manufacturers found.", null));
    }

    @GetMapping(value={"/getUnverifiedManufacturers"})
    public ResponseEntity<ApiResponse> getUnverifiedManufacturers() {
        List<Manufacturer> unverifiedManufacturers = this.manufacturerService.findByFlagOrderByCreatedAtDesc(false);
        return unverifiedManufacturers != null && !unverifiedManufacturers.isEmpty() ? ResponseEntity.ok(new ApiResponse("success", "Unverified manufacturers retrieved successfully.", unverifiedManufacturers)) : ResponseEntity.ok(new ApiResponse("failure", "No unverified manufacturers found.", null));
    }

    @GetMapping(value={"/getUnverifiedServiceProviders"})
    public ResponseEntity<ApiResponse> getUnverifiedServiceProviders() {
        List<ServiceProvider> unverifiedProviders = this.serviceProviderService.findByFlagOrderByCreatedAtDesc(false);
        return unverifiedProviders != null && !unverifiedProviders.isEmpty() ? ResponseEntity.ok(new ApiResponse("success", "Unverified service providers retrieved successfully.", unverifiedProviders.stream().map(this::convertToMap).collect(Collectors.toList()))) : ResponseEntity.ok(new ApiResponse("failure", "No unverified service providers found.", null));
    }

    @GetMapping(value={"/getVerifiedServiceProviders"})
    public ResponseEntity<ApiResponse> getVerifiedServiceProviders() {
        List<ServiceProvider> verifiedProviders = this.serviceProviderService.findByFlagOrderByCreatedAtDesc(true);
        return verifiedProviders != null && !verifiedProviders.isEmpty() ? ResponseEntity.ok(new ApiResponse("success", "Verified service providers retrieved successfully.", verifiedProviders.stream().map(this::convertToMap).collect(Collectors.toList()))) : ResponseEntity.ok(new ApiResponse("failure", "No Verified service providers found.", null));
    }

    @PostMapping(value={"/saveBannerImage"})
    public ResponseEntity<?> uploadFile(@RequestParam(value="image") MultipartFile file, HttpServletRequest request) {
        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", "No file uploaded", null));
            }
            String fileName = this.fileStorageService.generateUniqueFilename(file.getOriginalFilename(), "Banner");
            String storedFileName = this.fileStorageService.storeFile(file, fileName);
            Banner banner = new Banner();
            banner.setImage(storedFileName);
            this.userService.save(banner);
            String scheme = request.getScheme();
            String serverName = request.getServerName();
            int serverPort = request.getServerPort();
            String contextPath = request.getContextPath();
            String fileUrl = String.format("%s://%s:%d%s/uploads/%s", scheme, serverName, serverPort, contextPath, storedFileName);
            return ResponseEntity.ok(new ApiResponse("success", "Banner image uploaded successfully", fileUrl));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("failure", "File upload failed: " + e.getMessage(), null));
        }
    }

    @GetMapping(value={"/getAllBannerImages"})
    public ResponseEntity<ApiResponse> getAllBannerImages(HttpServletRequest req) {
        try {
            List<Banner> bannerImagesList = this.userService.findAll();
            bannerImagesList.sort((b1, b2) -> b2.getId().compareTo(b1.getId()));
            String scheme = req.getScheme();
            String serverName = req.getServerName();
            int serverPort = req.getServerPort();
            String contextPath = req.getContextPath();
            String baseUrl = String.format("%s://%s:%d%s/uploads/", scheme, serverName, serverPort, contextPath);
            ArrayList data = new ArrayList();
            for (Banner banner : bannerImagesList) {
                if (banner.getImage() == null || banner.getImage().isEmpty()) continue;
                HashMap<String, Object> bannerData = new HashMap<String, Object>();
                bannerData.put("id", banner.getId());
                bannerData.put("bannerImageUrl", banner.getImage());
                bannerData.put("WrongURL", baseUrl + banner.getImage());
                data.add(bannerData);
            }
            return ResponseEntity.ok(new ApiResponse("success", "Banner images retrieved successfully", data));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Failed to fetch banner images: " + e.getMessage(), null));
        }
    }

    @DeleteMapping(value={"/deleteBannerImage"})
    public ResponseEntity<ApiResponse> deleteBannerImage(@RequestParam Long id) {
        if (!this.userService.existsById(id)) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Banner image not found with ID: " + id, null));
        }
        try {
            Banner banner = this.userService.findBannerImageById(id);
            if (banner.getImage() != null && !banner.getImage().isEmpty()) {
                this.fileStorageService.deleteFile(banner.getImage().trim());
            }
            this.userService.deleteById(id);
            return ResponseEntity.ok(new ApiResponse("success", "Banner image deleted successfully", null));
        }
        catch (FileStorageException e) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "File deletion failed: " + e.getMessage(), null));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Deletion failed: " + e.getMessage(), null));
        }
    }

    @PostMapping(value={"/updateServiceProviderStatus"})
    public ResponseEntity<ApiResponse> updateServiceProviderStatus(@RequestParam Long id) {
        try {
            Optional<ServiceProvider> serviceProviderOpt = this.serviceProviderService.findById(id);
            if (serviceProviderOpt.isPresent()) {
                ServiceProvider serviceProvider = serviceProviderOpt.get();
                serviceProvider.setFlag(true);
                this.serviceProviderService.save(serviceProvider);
                return ResponseEntity.ok(new ApiResponse("success", "Service Provider Approve successfully!", null));
            }
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Service Provider not found!", null));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }

    @PostMapping(value={"/updateSellerStatus"})
    public ResponseEntity<ApiResponse> updateSellerStatus(@RequestParam Long id) {
        try {
            Optional<Seller> sellerOpt = this.sellerService.findById(id);
            if (sellerOpt.isPresent()) {
                Seller seller = sellerOpt.get();
                seller.setFlag(true);
                this.sellerService.save(seller);
                return ResponseEntity.ok(new ApiResponse("success", "Seller Approve successfully!", null));
            }
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Seller not found!", null));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }

    @PostMapping(value={"/updateManufacturerStatus"})
    public ResponseEntity<ApiResponse> updateManufacturerStatus(@RequestParam Long id) {
        try {
            Optional<Manufacturer> manufacturerOpt = this.manufacturerService.findById(id);
            if (manufacturerOpt.isPresent()) {
                Manufacturer manufacturer = manufacturerOpt.get();
                manufacturer.setFlag(true);
                this.manufacturerService.save(manufacturer);
                return ResponseEntity.ok(new ApiResponse("success", "Manufacturer Approve successfully!", null));
            }
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Manufacturer not found!", null));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }

    @GetMapping(value={"/getStatusCountsOnDashboard"})
    public ResponseEntity<ApiResponse> getStatusCounts() {
        try {
            HashMap<String, Long> counts = new HashMap<String, Long>();
            long totalCustomer = this.customerService.count();
            counts.put("totalCustomer", totalCustomer);
            long totalServiceProviders = this.serviceProviderService.count();
            long activeServiceProviders = this.serviceProviderService.countByFlag(true);
            long inactiveServiceProviders = totalServiceProviders - activeServiceProviders;
            counts.put("totalServiceProviders", totalServiceProviders);
            counts.put("activeServiceProviders", activeServiceProviders);
            counts.put("inactiveServiceProviders", inactiveServiceProviders);
            long totalSellers = this.sellerService.count();
            long activeSellers = this.sellerService.countByFlag(true);
            long inactiveSellers = totalSellers - activeSellers;
            counts.put("totalSellers", totalSellers);
            counts.put("activeSellers", activeSellers);
            counts.put("inactiveSellers", inactiveSellers);
            long totalManufacturers = this.manufacturerService.count();
            long activeManufacturers = this.manufacturerService.countByFlag(true);
            long inactiveManufacturers = totalManufacturers - activeManufacturers;
            counts.put("totalManufacturers", totalManufacturers);
            counts.put("activeManufacturers", activeManufacturers);
            counts.put("inactiveManufacturers", inactiveManufacturers);
            return ResponseEntity.ok(new ApiResponse("success", "Dashboard status counts retrieved successfully", counts));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }

    @PostMapping(value={"/saveQualification"})
    public ResponseEntity<ApiResponse> saveQualification(@RequestBody Qualification entity) {
        try {
            if (entity.getQualificationName() == null || entity.getQualificationName().isEmpty()) {
                return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Qualification name cannot be null or empty.", null));
            }
            Qualification savedEntity = this.userService.saveQualification(entity);
            return ResponseEntity.ok(new ApiResponse("success", "Qualification saved successfully.", savedEntity));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }

    @DeleteMapping(value={"/deleteQualification/{id}"})
    public ResponseEntity<ApiResponse> deleteQualification(@PathVariable Long id) {
        try {
            this.userService.deleteQualification(id);
            HashMap<String, Long> responseData = new HashMap<String, Long>();
            responseData.put("deletedId", id);
            return ResponseEntity.ok(new ApiResponse("success", "Qualification deleted successfully.", responseData));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }

    @GetMapping(value={"/getQualification"})
    public ResponseEntity<ApiResponse> getAllQualifications() {
        try {
            List<Qualification> entities = this.userService.getAllQualifications();
            if (entities.isEmpty()) {
                return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("success", "No qualifications found.", null));
            }
            return ResponseEntity.ok(new ApiResponse("success", "Qualifications retrieved successfully.", entities));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }

    @PostMapping(value={"/saveSellerType"})
    public ResponseEntity<ApiResponse> saveSellerType(@RequestBody SellerType entity) {
        try {
            if (entity.getSellerType() == null || entity.getSellerType().isEmpty()) {
                return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Seller Type cannot be null or empty.", null));
            }
            SellerType savedEntity = this.userService.saveSellerType(entity);
            return ResponseEntity.ok(new ApiResponse("success", "Seller Type saved successfully.", savedEntity));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }

    @DeleteMapping(value={"/deleteSellerType/{id}"})
    public ResponseEntity<ApiResponse> deleteSellerType(@PathVariable Long id) {
        try {
            this.userService.deleteSellerType(id);
            HashMap<String, Long> responseData = new HashMap<String, Long>();
            responseData.put("deletedId", id);
            return ResponseEntity.ok(new ApiResponse("success", "Seller Type deleted successfully.", responseData));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }

    @GetMapping(value={"/getSellerType"})
    public ResponseEntity<ApiResponse> getAllSellerTypes() {
        try {
            List<SellerType> entities = this.userService.getAllSellerTypes();
            if (entities.isEmpty()) {
                return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("success", "No Seller Types found.", null));
            }
            return ResponseEntity.ok(new ApiResponse("success", "Seller Types retrieved successfully.", entities));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }

    @PostMapping(value={"/saveTypeOfProfession"})
    public ResponseEntity<ApiResponse> addType(@RequestBody TypeOfProfession type) {
        try {
            TypeOfProfession savedType = this.userService.saveTypeOfProfession(type);
            return ResponseEntity.ok(new ApiResponse("success", "Type of Profession added successfully", savedType));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", "Failed to add Type of Profession", null));
        }
    }

    @GetMapping(value={"/getAllTypeOfProfession"})
    public ResponseEntity<ApiResponse> getAllTypes() {
        try {
            List<TypeOfProfessionDTO> types = this.userService.getAllTypeOfProfession();
            return ResponseEntity.ok(new ApiResponse("success", "Fetched all Type of Professions", types));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", "Failed to fetch data", null));
        }
    }

    @DeleteMapping(value={"/deleteTypeOfProfessionById/{id}"})
    public ResponseEntity<ApiResponse> deleteType(@PathVariable Long id) {
        try {
            this.userService.deleteTypeOfProfessionById(id);
            return ResponseEntity.ok(new ApiResponse("success", "Deleted successfully", null));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", "Deletion failed", null));
        }
    }

    @PostMapping(value={"/saveServiceOrConsultantFor"})
    public ResponseEntity<?> addServiceOrConsultantFor(@RequestParam String serviceOrConsultantFor, @RequestParam Long typeOfProfessionId, @RequestParam(value="image") MultipartFile file) throws IOException {
        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", "No image file uploaded", null));
            }
            Optional typeOpt = this.typeOfProfessionRepository.findById(typeOfProfessionId);
            if (!typeOpt.isPresent()) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", "Invalid TypeOfProfession ID", null));
            }
            String fileName = this.fileStorageService.generateUniqueFilename(file.getOriginalFilename(), "Provider");
            String storedFileName = this.fileStorageService.storeFile(file, fileName);
            ServiceOrConsultantFor service = new ServiceOrConsultantFor();
            service.setProviderFor(serviceOrConsultantFor);
            service.setTypeOfProfession((TypeOfProfession)typeOpt.get());
            service.setImage(storedFileName);
            ServiceOrConsultantFor savedService = this.userService.saveServiceOrConsultantFor(service);
            return ResponseEntity.ok(new ApiResponse("success", "Provider For saved successfully", savedService));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", "Failed to save Provider For", e.getMessage()));
        }
    }

    @GetMapping(value={"/getAllServiceOrConsultantFor"})
    public ResponseEntity<ApiResponse> getAllServiceOrConsultantFor() {
        List<ServiceOrConsultantFor> services = this.userService.getAllServiceOrConsultantFor();
        List responseList = services.stream().map(service -> {
            HashMap<String, Object> serviceData = new HashMap<String, Object>();
            serviceData.put("id", service.getId());
            serviceData.put("providerFor", service.getProviderFor());
            serviceData.put("image", service.getImage());
            if (service.getTypeOfProfession() != null) {
                serviceData.put("typeOfProfession", service.getTypeOfProfession().getTypeOfProfession());
            } else {
                serviceData.put("typeOfProfession", null);
            }
            return serviceData;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(new ApiResponse("success", "ServiceOrConsultantFor retrieved successfully", responseList));
    }

    @GetMapping(value={"/getAllServiceOrConsultantForByProfession/{typeOfProfessionId}"})
    public ResponseEntity<ApiResponse> getServicesByProfession(@PathVariable Long typeOfProfessionId) {
        try {
            List<ServiceOrConsultantFor> services = this.userService.findByTypeOfProfessionId(typeOfProfessionId);
            return ResponseEntity.ok(new ApiResponse("success", "Provider For retrieved successfully", services));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to retrieve services", null));
        }
    }

    @DeleteMapping(value={"/deleteServiceOrConsultantForById/{id}"})
    public ResponseEntity<ApiResponse> deleteServiceOrConsultantForById(@PathVariable Long id) {
        try {
            this.userService.deleteServiceOrConsultantForById(id);
            return ResponseEntity.ok(new ApiResponse("success", "ServiceOrConsultantFor deleted successfully", null));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to delete ServiceOrConsultantFor", null));
        }
    }

    @PostMapping(value={"/saveSkills"})
    public ResponseEntity<ApiResponse> saveSkill(@RequestBody Skills skill) {
        try {
            Skills savedSkill = this.userService.saveSkill(skill);
            return ResponseEntity.ok(new ApiResponse("success", "Skill saved successfully", savedSkill));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to save skill", null));
        }
    }

    @GetMapping(value={"/getAllSkills"})
    public ResponseEntity<ApiResponse> getAllSkills() {
        try {
            List<SkillsDTO> skills = this.userService.getAllSkills();
            return ResponseEntity.ok(new ApiResponse("success", "Skills retrieved successfully", skills));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to retrieve skills", null));
        }
    }

    @GetMapping(value={"/getSkillsByService/{serviceId}"})
    public ResponseEntity<ApiResponse> getSkillsByService(@PathVariable Long serviceId) {
        try {
            List<Skills> skills = this.userService.findByServiceOrConsultantForId(serviceId);
            List skillsDTOList = skills.stream().map(SkillsDTO::new).collect(Collectors.toList());
            return ResponseEntity.ok(new ApiResponse("success", "Skills retrieved successfully", skillsDTOList));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to retrieve skills", null));
        }
    }

    @DeleteMapping(value={"/deleteSkillById/{id}"})
    public ResponseEntity<ApiResponse> deleteSkillById(@PathVariable Long id) {
        try {
            this.userService.deleteSkillById(id);
            return ResponseEntity.ok(new ApiResponse("success", "Skill deleted successfully", null));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to delete skill", null));
        }
    }

    @PostMapping(value={"/saveExpertise"})
    public ResponseEntity<ApiResponse> saveExpertise(@RequestBody Expertise expertise) {
        try {
            Expertise savedExpertise = this.userService.saveExpertise(expertise);
            return ResponseEntity.ok(new ApiResponse("success", "Expertise saved successfully", savedExpertise));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to save skill", null));
        }
    }

    @GetMapping(value={"/getAllExpertise"})
    public ResponseEntity<ApiResponse> getAllExpertise() {
        try {
            List<ExpertiseDTO> Expertise2 = this.userService.getAllExpertise();
            return ResponseEntity.ok(new ApiResponse("success", "Expertise retrieved successfully", Expertise2));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to retrieve Expertise", null));
        }
    }

    @GetMapping(value={"/getExpertiseByService/{serviceId}"})
    public ResponseEntity<ApiResponse> getExpertiseByService(@PathVariable Long serviceId) {
        try {
            List<Expertise> expertise = this.userService.findByServiceId(serviceId);
            List expertiseDTOList = expertise.stream().map(ExpertiseDTO::new).collect(Collectors.toList());
            return ResponseEntity.ok(new ApiResponse("success", "Expertise retrieved successfully", expertiseDTOList));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to retrieve Expertise", null));
        }
    }

    @DeleteMapping(value={"/deleteExpertiseById/{id}"})
    public ResponseEntity<ApiResponse> deleteExpertiseById(@PathVariable Long id) {
        try {
            this.userService.deleteExpertiseById(id);
            return ResponseEntity.ok(new ApiResponse("success", "Skill deleted successfully", null));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to delete skill", null));
        }
    }

    private String addCounterToFilename(String filename, int counter) {
        int dotIndex = filename.lastIndexOf(".");
        if (dotIndex == -1) {
            return filename + "_" + counter;
        }
        String name = filename.substring(0, dotIndex);
        String extension = filename.substring(dotIndex);
        return name + "_" + counter + extension;
    }

    @PostMapping(value={"/saveMembership"})
    public ResponseEntity<ApiResponse> saveMemberShip(@RequestBody MemberShip membership) {
        try {
            MemberShip savedmember = this.userService.saveMembership(membership);
            return ResponseEntity.ok(new ApiResponse("success", "MemberShip saved successfully", savedmember));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to save MemberShip", null));
        }
    }

    @GetMapping(value={"/getAllMemberShip"})
    public ResponseEntity<ApiResponse> getAllMemberShip() {
        try {
            List<MembershipDTO> member = this.userService.getAllMemberShip();
            return ResponseEntity.ok(new ApiResponse("success", "Membership retrieved successfully", member));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to retrieve Membership", null));
        }
    }

    @GetMapping(value={"/getMembershipByService/{serviceId}"})
    public ResponseEntity<ApiResponse> getMembershipByService(@PathVariable Long serviceId) {
        try {
            List<MembershipDTO> memberships = this.userService.getMembershipByServiceId(serviceId);
            return ResponseEntity.ok(new ApiResponse("success", "Memberships retrieved successfully", memberships));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to retrieve memberships by service ID", null));
        }
    }

    @DeleteMapping(value={"/deleteMembershipById/{id}"})
    public ResponseEntity<ApiResponse> deleteMemberShipById(@PathVariable Long id) {
        try {
            this.userService.deleteMembershipById(id);
            return ResponseEntity.ok(new ApiResponse("success", "Membership deleted successfully", null));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to delete membership", null));
        }
    }

    @PostMapping(value={"/saveWorkIsFor"})
    public ResponseEntity<ApiResponse> saveWorkIsFor(@RequestBody Map<String, Object> payload) {
        try {
            WorkIsFor workisfor = new WorkIsFor();
            workisfor.setWorkIsForName(requiredPayloadText(payload, "workIsForName"));
            workisfor.setProviderFor(requiredPayloadText(payload, "providerFor"));
            workisfor.setTypeOfProfession(requiredProfession(payload));
            workisfor.setService(requiredService(payload));
            this.userService.saveWorkIsFor(workisfor);
            return ResponseEntity.ok(new ApiResponse("success", "Work Is For saved successfully", null));
        }
        catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to save Work Is For: " + e.getMessage(), null));
        }
    }

    @GetMapping(value={"/getAllWorkIsFor"})
    public ResponseEntity<ApiResponse> getAllWorkIsFor() {
        try {
            List<WorkIsForDTO> work = this.userService.getAllWorkIsFor();
            return ResponseEntity.ok(new ApiResponse("success", "Work Is For retrieved successfully", work));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to retrieve Work Is For", null));
        }
    }

    @GetMapping(value={"/getworkIsForbyProviderFor/{providerFor}"})
    public ResponseEntity<ApiResponse> getByProfessionWorkIsFor(@PathVariable String providerFor) {
        List<WorkIsFor> result = this.userService.getAllForProfessionWorkIsFor(providerFor);
        if (result.isEmpty()) {
            return ResponseEntity.status((int)404).body(new ApiResponse("error", "No data found for providerFor: " + providerFor, null));
        }
        return ResponseEntity.ok(new ApiResponse("success", "Data fetched successfully for providerFor: " + providerFor, result));
    }

    @DeleteMapping(value={"/deleteWorkIsForById/{id}"})
    public ResponseEntity<ApiResponse> deleteWorkIsForById(@PathVariable Long id) {
        try {
            this.userService.deleteWorkIsForById(id);
            return ResponseEntity.ok(new ApiResponse("success", "Work Is For deleted successfully", null));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to delete Work Is For", null));
        }
    }

    @PostMapping(value={"/saveInstallationWork"})
    public ResponseEntity<ApiResponse> saveInstallationWork(@RequestBody Map<String, Object> payload) {
        try {
            InstallationWork installationWork = new InstallationWork();
            installationWork.setInstallationWorkName(requiredPayloadText(payload, "installationWorkName"));
            installationWork.setProviderFor(requiredPayloadText(payload, "providerFor"));
            installationWork.setTypeOfProfession(requiredProfession(payload));
            installationWork.setService(requiredService(payload));
            this.userService.saveInstallationWork(installationWork);
            return ResponseEntity.ok(new ApiResponse("success", "Installation Work saved successfully", null));
        }
        catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to save Installation Work: " + e.getMessage(), null));
        }
    }

    @GetMapping(value={"/getAllInstallmentWork"})
    public ResponseEntity<ApiResponse> getAllInstallmentWork() {
        try {
            List<InstallationWorkDTO> installment = this.userService.getAllInstallmentWork();
            return ResponseEntity.ok(new ApiResponse("success", "Installment Work retrieved successfully", installment));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to retrieve Installment Work", null));
        }
    }

    @GetMapping(value={"/getInstallmentWorkbyProviderFor/{providerFor}"})
    public ResponseEntity<ApiResponse> getByProfessionInstallmentWork(@PathVariable String providerFor) {
        List<InstallationWork> result = this.userService.getAllForProfessionInstallmentWork(providerFor);
        if (result.isEmpty()) {
            return ResponseEntity.status((int)404).body(new ApiResponse("error", "No data found for providerFor: " + providerFor, null));
        }
        return ResponseEntity.ok(new ApiResponse("success", "Data fetched successfully for providerFor: " + providerFor, result));
    }

    @DeleteMapping(value={"/deleteInstallmentWorkById/{id}"})
    public ResponseEntity<ApiResponse> deleteInstallmentWorkById(@PathVariable Long id) {
        try {
            this.userService.deleteInstallmentWorkById(id);
            return ResponseEntity.ok(new ApiResponse("success", "Installment Work deleted successfully", null));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to delete Installment Work", null));
        }
    }

    @PostMapping(value={"/saveRepairingWork"})
    public ResponseEntity<ApiResponse> saveRepairingWork(@RequestBody Map<String, Object> payload) {
        try {
            RepairingWork repairingWork = new RepairingWork();
            repairingWork.setRepairingWorkName(requiredPayloadText(payload, "repairingWorkName"));
            repairingWork.setProviderFor(requiredPayloadText(payload, "providerFor"));
            repairingWork.setTypeOfProfession(requiredProfession(payload));
            repairingWork.setService(requiredService(payload));
            this.userService.saveRepairingWork(repairingWork);
            return ResponseEntity.ok(new ApiResponse("success", "Repairing Work saved successfully", null));
        }
        catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to save Repairing Work: " + e.getMessage(), null));
        }
    }

    @GetMapping(value={"/getAllRepairingWork"})
    public ResponseEntity<ApiResponse> getAllRepairingWork() {
        try {
            List<RepairingWorkDTO> repairing = this.userService.getAllRepairingWork();
            return ResponseEntity.ok(new ApiResponse("success", "Repairing Work retrieved successfully", repairing));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to retrieve Repairing Work", null));
        }
    }

    @GetMapping(value={"/getRepairingWorkbyProviderFor/{providerFor}"})
    public ResponseEntity<ApiResponse> getByProfessionRepairingWork(@PathVariable String providerFor) {
        List<RepairingWork> result = this.userService.getAllForProfessionRepairingWork(providerFor);
        if (result.isEmpty()) {
            return ResponseEntity.status((int)404).body(new ApiResponse("error", "No data found for providerFor: " + providerFor, null));
        }
        return ResponseEntity.ok(new ApiResponse("success", "Data fetched successfully for providerFor: " + providerFor, result));
    }

    @DeleteMapping(value={"/deleteRepairingWorkById/{id}"})
    public ResponseEntity<ApiResponse> deleteRepairingWorkById(@PathVariable Long id) {
        try {
            this.userService.deleteRepairingWorkById(id);
            return ResponseEntity.ok(new ApiResponse("success", "Repairing Work deleted successfully", null));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to delete Repairing Work", null));
        }
    }

    @PostMapping(value={"/saveConsultancy"})
    public ResponseEntity<ApiResponse> saveConsultancy(@RequestBody Map<String, Object> payload) {
        try {
            Consultancy consultancy = new Consultancy();
            consultancy.setConsultancyName(requiredPayloadText(payload, "consultancyName"));
            consultancy.setProviderFor(requiredPayloadText(payload, "providerFor"));
            consultancy.setTypeOfProfession(requiredProfession(payload));
            consultancy.setService(requiredService(payload));
            this.userService.saveConsultancy(consultancy);
            return ResponseEntity.ok(new ApiResponse("success", "Consultancy saved successfully", null));
        }
        catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to save Consultancy: " + e.getMessage(), null));
        }
    }

    @GetMapping(value={"/getAllConsultancy"})
    public ResponseEntity<ApiResponse> getAllConsultancy() {
        try {
            List<ConsultancyDTO> consultant = this.userService.getAllConsultancy();
            return ResponseEntity.ok(new ApiResponse("success", "Consultancy retrieved successfully", consultant));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to retrieve Consultancy", null));
        }
    }

    @GetMapping(value={"/getConsultancybyProviderFor/{providerFor}"})
    public ResponseEntity<ApiResponse> getByProfessionConsultancy(@PathVariable String providerFor) {
        List<Consultancy> result = this.userService.getAllForProfessionConsultancy(providerFor);
        if (result.isEmpty()) {
            return ResponseEntity.status((int)404).body(new ApiResponse("error", "No data found for providerFor: " + providerFor, null));
        }
        return ResponseEntity.ok(new ApiResponse("success", "Data fetched successfully for providerFor: " + providerFor, result));
    }

    @DeleteMapping(value={"/deleteConsultancyById/{id}"})
    public ResponseEntity<ApiResponse> deleteConsultancyById(@PathVariable Long id) {
        try {
            this.userService.deleteConsultancyById(id);
            return ResponseEntity.ok(new ApiResponse("success", "Consultancy deleted successfully", null));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", "Failed to delete Consultancy", null));
        }
    }

    private Map<String, Object> convertToMap(ServiceProvider provider) {
        Optional<Service> serviceOpt;
        HashMap<String, Object> map = new HashMap<String, Object>();
        map.put("id", provider.getId());
        map.put("username", provider.getUsername());
        map.put("name", provider.getName());
        map.put("mobileNo", provider.getMobileNo());
        map.put("email", provider.getEmail());
        map.put("address", provider.getAddress());
        map.put("typeOfProfession", provider.getTypeOfProfession());
        map.put("modeOfService", provider.getModeOfService());
        map.put("teamOf", provider.getTeamOf());
        map.put("gender", provider.getGender());
        map.put("providerName", provider.getProviderName());
        map.put("availibility", provider.getAvailibility());
        map.put("latitude", provider.getLatitude());
        map.put("longitude", provider.getLongitude());
        map.put("facebook", provider.getFacebook());
        map.put("instagram", provider.getInstagram());
        map.put("linkedin", provider.getLinkedin());
        map.put("createdAt", provider.getCreatedAt());
        map.put("flag", provider.isFlag());
        map.put("membershipType", "Free Membership");
        map.put("membershipStatus", "ACTIVE");
        map.put("membershipEndDate", null);
        Optional<User> userOpt = this.userRepository.findByUsernameAndRole(provider.getUsername(), Role.SERVICE_PROVIDER);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            map.put("referralCode", user.getReferralCode());
            map.put("referredByCode", user.getReferredByCode());
            this.userMembershipRepository.findTopByUserIdAndRoleOrderByIdDesc(user.getId(), Role.SERVICE_PROVIDER).ifPresent(membership -> {
                if (membership.getPlan() != null) {
                    map.put("membershipType", membership.getPlan().getPlanName());
                }
                map.put("membershipStatus", membership.getStatus());
                map.put("membershipEndDate", membership.getEndDate());
            });
        }
        if ((serviceOpt = this.serviceRepository.findByServiceProvider(provider)).isPresent()) {
            Service service = serviceOpt.get();
            map.put("providerFor", service.getProviderFor());
            map.put("experiance", service.getExperiance());
            map.put("qualification", service.getQualification());
            map.put("spRegMembership", service.getSpRegMembership());
            map.put("skills", service.getSkills());
            map.put("expertise", service.getExpertise());
            map.put("providerRange", service.getProviderRange());
            map.put("visitCharge", service.getVisitCharge());
            map.put("rateList", service.getRateList());
            map.put("serviceId", service.getId());
        }
        return map;
    }

    @GetMapping(value={"/providerAnalytics"})
    public ResponseEntity<List<Map<String, Object>>> getProviderAnalytics() {
        List<Object[]> results = this.serviceProviderRepository.countProvidersByService();
        ArrayList response = new ArrayList();
        for (Object[] row : results) {
            HashMap<String, Object> map = new HashMap<String, Object>();
            map.put("service", row[0]);
            map.put("count", row[1]);
            response.add(map);
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping(value={"/sellerAnalytics"})
    public ResponseEntity<ApiResponse> getSellerAnalytics() {
        Map<String, Map<String, Object>> brands = new java.util.TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (com.KAMKEAPP.model.Brand brand : this.brandRepository.findAll()) {
            if (brand.getBrandName() == null || brand.getBrandName().trim().isEmpty()) {
                continue;
            }
            Map<String, Object> analytics = brands.get(brand.getBrandName());
            if (analytics == null) {
                analytics = new HashMap<>();
                analytics.put("brand", brand.getBrandName());
                analytics.put("brandListings", 0L);
                analytics.put("sellerCount", 0L);
                brands.put(brand.getBrandName(), analytics);
            }
            analytics.put("brandListings", ((Long) analytics.get("brandListings")) + 1L);
        }
        Map<String, Long> sellersByBrand = new java.util.TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Object[] row : this.sellerProductRepository.countSellersByBrand()) {
            sellersByBrand.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }
        for (Map.Entry<String, Map<String, Object>> entry : brands.entrySet()) {
            entry.getValue().put("sellerCount", sellersByBrand.getOrDefault(entry.getKey(), 0L));
        }
        Map<String, Object> data = new HashMap<>();
        data.put("totalBrands", brands.size());
        data.put("brands", new ArrayList<>(brands.values()));
        return ResponseEntity.ok(new ApiResponse("success", "Brand and seller analytics fetched", data));
    }

    @PostMapping(value={"/sendPushNotification"})
    public ResponseEntity<ApiResponse> sendPushNotification(
            @RequestBody Map<String, String> payload, Authentication authentication) {
        boolean isAdmin = authentication != null && authentication.isAuthenticated()
                && authentication.getAuthorities().stream()
                        .anyMatch(authority -> "ADMIN".equals(authority.getAuthority()));
        if (!isAdmin) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("error", "Only administrators can send push notifications.", null));
        }
        if (payload == null) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse("error", "A notification payload is required.", null));
        }
        try {
            Map<String, Integer> delivery = this.adminNotificationService.send(
                    payload.get("targetAudience"), payload.get("title"), payload.get("message"));
            int failedDevices = delivery.get("failedDevices");
            if (failedDevices > 0) {
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                        .body(new ApiResponse("error", "Push delivery failed for some devices.", delivery));
            }
            return ResponseEntity.ok(new ApiResponse("success", "Push notification delivered.", delivery));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(new ApiResponse("error", e.getMessage(), null));
        } catch (com.google.firebase.messaging.FirebaseMessagingException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(new ApiResponse("error", "Firebase push delivery failed: " + e.getMessage(), null));
        }
    }

    @GetMapping(value={"/membersReport"})
    public ResponseEntity<ApiResponse> getMembersReport() {
        try {
            long totalUsers = this.userRepository.findAll().size();
            long activeMembers = this.userMembershipRepository.findAll().stream().filter(um -> "ACTIVE".equalsIgnoreCase(um.getStatus())).map(um -> um.getUserId()).distinct().count();
            HashMap<String, Long> report = new HashMap<String, Long>();
            report.put("totalRegistered", totalUsers);
            report.put("activeMembers", activeMembers);
            report.put("inactiveMembers", totalUsers - activeMembers);
            return ResponseEntity.ok(new ApiResponse("success", "Members report fetched", report));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping(value={"/referralReport"})
    public ResponseEntity<ApiResponse> getReferralReport(@RequestParam String referralCode) {
        try {
            List users = this.userRepository.findAll().stream().filter(u -> referralCode.equals(u.getReferredByCode())).collect(Collectors.toList());
            return ResponseEntity.ok(new ApiResponse("success", "Referral report fetched", users));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping(value={"/listedServices"})
    public ResponseEntity<ApiResponse> getListedServices() {
        try {
            List services = this.serviceRepository.findAll();
            return ResponseEntity.ok(new ApiResponse("success", "Listed services fetched", services));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping(value={"/revenueReport"})
    public ResponseEntity<ApiResponse> getRevenueReport() {
        try {
            List<UserMembership> memberships = this.userMembershipRepository.findAll();
            double totalRevenue = memberships.stream().filter(m -> "ACTIVE".equalsIgnoreCase(m.getStatus()) || "EXPIRED".equalsIgnoreCase(m.getStatus())).mapToDouble(m -> m.getPlan() != null ? m.getPlan().getPrice() : 0.0).sum();
            HashMap<String, Double> report = new HashMap<String, Double>();
            report.put("totalRevenue", totalRevenue);
            return ResponseEntity.ok(new ApiResponse("success", "Revenue report fetched", report));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    private String requiredPayloadText(Map<String, Object> payload, String field) {
        Object value = payload == null ? null : payload.get(field);
        if (!(value instanceof String) || ((String) value).trim().isEmpty()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return ((String) value).trim();
    }

    private TypeOfProfession requiredProfession(Map<String, Object> payload) {
        Long id = requiredRelationId(payload, "typeOfProfession");
        TypeOfProfession profession = this.userService.findTypeOfProfessionById(id);
        if (profession == null) {
            throw new IllegalArgumentException("typeOfProfession id " + id + " was not found.");
        }
        return profession;
    }

    private ServiceOrConsultantFor requiredService(Map<String, Object> payload) {
        Long id = requiredRelationId(payload, "service");
        ServiceOrConsultantFor service = this.userService.findServiceOrConsultantForById(id);
        if (service == null) {
            throw new IllegalArgumentException("service id " + id + " was not found.");
        }
        return service;
    }

    private Long requiredRelationId(Map<String, Object> payload, String relationName) {
        Object relation = payload == null ? null : payload.get(relationName);
        if (!(relation instanceof Map)) {
            throw new IllegalArgumentException(relationName + ".id is required.");
        }
        Object rawId = ((Map<?, ?>) relation).get("id");
        try {
            if (rawId instanceof Number) {
                return ((Number) rawId).longValue();
            }
            if (rawId instanceof String && !((String) rawId).trim().isEmpty()) {
                return Long.valueOf(((String) rawId).trim());
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(relationName + ".id must be a valid integer.");
        }
        throw new IllegalArgumentException(relationName + ".id is required.");
    }
}
