package com.KAMKEAPP.controller;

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

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.ConsultancyDTO;
import com.KAMKEAPP.DTOs.ExpertiseDTO;
import com.KAMKEAPP.DTOs.InstallationWorkDTO;
import com.KAMKEAPP.DTOs.MembershipDTO;
import com.KAMKEAPP.DTOs.RepairingWorkDTO;
import com.KAMKEAPP.DTOs.SkillsDTO;
import com.KAMKEAPP.DTOs.SpecificRegistrationDTO;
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
import com.KAMKEAPP.model.ServiceOrConsultantFor;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.Skills;
import com.KAMKEAPP.model.SpecificRegistrationMaster;
import com.KAMKEAPP.model.TypeOfProfession;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.WorkIsFor;
import com.KAMKEAPP.repo.TypeOfProfessionRepository;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.FileStorageService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import com.KAMKEAPP.service.UserService;
import com.KAMKEAPP.util.FileStorageException;
import com.KAMKEAPP.util.UrlUtils;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAuthority('ADMIN')")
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
	FileStorageService fileStorageService;

	// Membership Plan

	@GetMapping("/getAllMembershipPlans")
	public ApiResponse getAllPlans() {
		List<MembershipPlan> plans = userService.getAllPlans();
		return plans != null && !plans.isEmpty()
				? new ApiResponse("success", "Membership plans retrieved successfully.", plans)
				: new ApiResponse("failure", "No membership plans found.", null);
	}

	@PostMapping("/saveOrUpdateMembershipPlan")
	public ApiResponse saveOrUpdatePlan(@RequestBody MembershipPlan plan) {
		if (plan.getId() == null) {
			userService.savePlan(plan);
			return new ApiResponse("success", "Membership plan saved successfully.", null);
		} else {
			userService.updatePlan(plan.getId(), plan);
			return new ApiResponse("success", "Membership plan updated successfully.", null);
		}
	}

	@GetMapping("/getMembershipPlanById/{id}")
	public ApiResponse getMembershipPlanById(@PathVariable Long id) {
		MembershipPlan plan = userService.getPlanById(id);

		return plan != null ? new ApiResponse("success", "Membership plan retrieved successfully.", plan)
				: new ApiResponse("failure", "Membership plan not found.", null);
	}

	@DeleteMapping("/deleteMembershipPlanById/{id}")
	public ApiResponse deletePlan(@PathVariable Long id) {
		userService.deletePlan(id);
		return new ApiResponse("success", "Membership plan deleted successfully.", null);
	}

	// DELETE Seller
	@DeleteMapping("/deleteSeller/{id}")
	@Transactional
	public ResponseEntity<ApiResponse> deleteSeller(@PathVariable Long id) {
		Optional<Seller> sellerOpt = sellerService.findById(id);

		if (!sellerOpt.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiResponse("error", "Seller not found!", null));
		}

		try {
			Seller seller = sellerOpt.get();
			sellerService.deleteSeller(id);
			userService.deleteByUsernameAndRole(seller.getUsername(), Role.SELLER);

			return ResponseEntity.ok(new ApiResponse("success", "Seller deleted successfully!", null));
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Error deleting seller: " + e.getMessage(), null));
		}
	}

	// DELETE Manufacturer
	@DeleteMapping("/deleteManufacturer/{id}")
	@Transactional
	public ResponseEntity<ApiResponse> deleteManufacturer(@PathVariable Long id) {
		Optional<Manufacturer> mfgOpt = manufacturerService.findById(id);

		if (!mfgOpt.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiResponse("error", "Manufacturer not found!", null));
		}

		try {
			Manufacturer mfg = mfgOpt.get();
			manufacturerService.deleteManufacturer(id);
			userService.deleteByUsernameAndRole(mfg.getUsername(), Role.MANUFACTURER);

			return ResponseEntity.ok(new ApiResponse("success", "Manufacturer deleted successfully!", null));
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Error deleting manufacturer: " + e.getMessage(), null));
		}
	}

	// DELETE Customer
	@DeleteMapping("/deleteCustomer/{id}")
	@Transactional
	public ResponseEntity<ApiResponse> deleteCustomer(@PathVariable Long id) {
		Optional<Customer> customerOpt = customerService.findById(id);

		if (!customerOpt.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiResponse("error", "Customer not found!", null));
		}

		try {
			Customer customer = customerOpt.get();
			customerService.deleteCustomer(id);
			userService.deleteByUsernameAndRole(customer.getUsername(), Role.CUSTOMER);

			return ResponseEntity.ok(new ApiResponse("success", "Customer deleted successfully!", null));
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Error deleting customer: " + e.getMessage(), null));
		}
	}

	// DELETE Service Provider
	@DeleteMapping("/deleteProvider/{id}")
	@Transactional
	public ResponseEntity<ApiResponse> deleteProvider(@PathVariable Long id) {
		Optional<ServiceProvider> providerOpt = serviceProviderService.findById(id);

		if (!providerOpt.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiResponse("error", "Provider not found!", null));
		}

		try {
			ServiceProvider provider = providerOpt.get();
			serviceProviderService.deleteServiceProvider(id);
			userService.deleteByUsernameAndRole(provider.getUsername(), Role.SERVICE_PROVIDER);

			return ResponseEntity.ok(new ApiResponse("success", "Provider deleted successfully!", null));
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Error deleting provider: " + e.getMessage(), null));
		}
	}

	// DELETE User
	@DeleteMapping("/deleteUser/{id}")
	@Transactional
	public ResponseEntity<ApiResponse> deleteUser(@PathVariable Long id) {
		Optional<User> userOpt = userService.findById(id);

		if (!userOpt.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("error", "User not found!", null));
		}

		try {

			userService.deleteUser(id);

			return ResponseEntity.ok(new ApiResponse("success", "User deleted successfully!", null));
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Error deleting User: " + e.getMessage(), null));
		}
	}

	// Get All
	@GetMapping("/getAllCustomers")
	public ApiResponse getAllCustomers() {
		List<Customer> customers = customerService.getAllCustomers();
		if (customers != null && !customers.isEmpty()) {
			return new ApiResponse("success", "Customers retrieved successfully.", customers);
		} else {
			return new ApiResponse("failure", "No customers found.", null);
		}
	}

	@GetMapping("/getAllServiceProviders")
	public ApiResponse getAllServiceProviders() {
		List<ServiceProvider> providers = serviceProviderService.getAllServiceProviders();
		if (providers != null && !providers.isEmpty()) {
			return new ApiResponse("success", "Service providers retrieved successfully.", providers);
		} else {
			return new ApiResponse("failure", "No service providers found.", null);
		}
	}

	@GetMapping("/getAllSellers")
	public ApiResponse getAllSellers() {
		List<Seller> sellers = sellerService.getAllSellers();
		if (sellers != null && !sellers.isEmpty()) {
			return new ApiResponse("success", "Sellers retrieved successfully.", sellers);
		} else {
			return new ApiResponse("failure", "No sellers found.", null);
		}
	}

	@GetMapping("/getAllManufacturers")
	public ApiResponse getAllManufacturers() {
		List<Manufacturer> manufacturers = manufacturerService.getAllManufacturers();
		if (manufacturers != null && !manufacturers.isEmpty()) {
			return new ApiResponse("success", "Manufacturers retrieved successfully.", manufacturers);
		} else {
			return new ApiResponse("failure", "No manufacturers found.", null);
		}
	}

	@GetMapping("/getVerifiedSellers")
	public ResponseEntity<ApiResponse> getVerifiedSellers() {
		List<Seller> verifiedSellers = sellerService.findByFlagOrderByCreatedAtDesc(true);

		return verifiedSellers != null && !verifiedSellers.isEmpty()
				? ResponseEntity
						.ok(new ApiResponse("success", "Verified sellers retrieved successfully.", verifiedSellers))
				: ResponseEntity.ok(new ApiResponse("failure", "No verified sellers found.", null));
	}

	@GetMapping("/getUnverifiedSellers")
	public ResponseEntity<ApiResponse> getUnverifiedSellers() {
		List<Seller> unverifiedSellers = sellerService.findByFlagOrderByCreatedAtDesc(false);

		return unverifiedSellers != null && !unverifiedSellers.isEmpty()
				? ResponseEntity
						.ok(new ApiResponse("success", "Unverified sellers retrieved successfully.", unverifiedSellers))
				: ResponseEntity.ok(new ApiResponse("failure", "No unverified sellers found.", null));
	}

	@GetMapping("/getVerifiedManufacturers")
	public ResponseEntity<ApiResponse> getVerifiedManufacturers() {
		List<Manufacturer> verifiedManufacturers = manufacturerService.findByFlagOrderByCreatedAtDesc(true);

		return verifiedManufacturers != null && !verifiedManufacturers.isEmpty()
				? ResponseEntity.ok(new ApiResponse("success", "Verified manufacturers retrieved successfully.",
						verifiedManufacturers))
				: ResponseEntity.ok(new ApiResponse("failure", "No verified manufacturers found.", null));
	}

	@GetMapping("/getUnverifiedManufacturers")
	public ResponseEntity<ApiResponse> getUnverifiedManufacturers() {
		List<Manufacturer> unverifiedManufacturers = manufacturerService.findByFlagOrderByCreatedAtDesc(false);

		return unverifiedManufacturers != null && !unverifiedManufacturers.isEmpty()
				? ResponseEntity.ok(new ApiResponse("success", "Unverified manufacturers retrieved successfully.",
						unverifiedManufacturers))
				: ResponseEntity.ok(new ApiResponse("failure", "No unverified manufacturers found.", null));
	}

	// Pending Providers

	@GetMapping("/getUnverifiedServiceProviders")
	public ResponseEntity<ApiResponse> getUnverifiedServiceProviders() {
		List<ServiceProvider> unverifiedProviders = serviceProviderService.findByFlagOrderByCreatedAtDesc(false);

		return unverifiedProviders != null && !unverifiedProviders.isEmpty()
				? ResponseEntity.ok(new ApiResponse("success", "Unverified service providers retrieved successfully.",
						unverifiedProviders))
				: ResponseEntity.ok(new ApiResponse("failure", "No unverified service providers found.", null));
	}

	@GetMapping("/getVerifiedServiceProviders")
	public ResponseEntity<ApiResponse> getVerifiedServiceProviders() {
		List<ServiceProvider> verifiedProviders = serviceProviderService.findByFlagOrderByCreatedAtDesc(true);

		return verifiedProviders != null && !verifiedProviders.isEmpty()
				? ResponseEntity.ok(new ApiResponse("success", "Verified service providers retrieved successfully.",
						verifiedProviders))
				: ResponseEntity.ok(new ApiResponse("failure", "No Verified service providers found.", null));
	}

	// Banner Image
	@PostMapping("/saveBannerImage")
	public ResponseEntity<?> uploadFile(@RequestParam("image") MultipartFile file) {
		try {
			if (file == null || file.isEmpty()) {
				return ResponseEntity.badRequest().body(new ApiResponse("error", "No file uploaded", null));
			}

			String fileName = fileStorageService.generateUniqueFilename(file.getOriginalFilename(), "Banner");
			String storedFileName = fileStorageService.storeFile(file, fileName);

			Banner banner = new Banner();
			banner.setImage(storedFileName);
			userService.save(banner);

			return ResponseEntity.ok(new ApiResponse("success", "Banner image uploaded successfully", storedFileName));

		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("failure", "File upload failed: " + e.getMessage(), null));
		}
	}

	// Get all banner images
	@GetMapping("/getAllBannerImages")
	public ResponseEntity<ApiResponse> getAllBannerImages(HttpServletRequest req) {
		try {
			String basepath = UrlUtils.getBaseImagePath(req);
			List<Banner> bannerImagesList = userService.findAll();

			List<Map<String, Object>> data = new ArrayList<>();
			for (Banner bannerImages : bannerImagesList) {
				if (bannerImages.getImage() != null && !bannerImages.getImage().isEmpty()) {
					Map<String, Object> bannerImageData = new HashMap<>();
					bannerImageData.put("id", bannerImages.getId());
					bannerImageData.put("bannerImages", bannerImages.getImage());
					data.add(bannerImageData);
				}
			}

			return ResponseEntity.ok(new ApiResponse("success", "Banner images retrieved successfully", data));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to fetch banner images: " + e.getMessage(), null));
		}
	}

	// Delete banner image
	@DeleteMapping("/deleteBannerImage")
	public ResponseEntity<ApiResponse> deleteBannerImage(@RequestParam Long id) {
		if (!userService.existsById(id)) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiResponse("error", "Banner image not found with ID: " + id, null));
		}

		try {
			Banner bannerImage = userService.findBannerImageById(id);

			// Split and delete each image using FileStorageService
			String[] imageNames = bannerImage.getImage().split(",");
			for (String imageName : imageNames) {
				fileStorageService.deleteFile(imageName); // Delegate deletion
			}

			userService.deleteById(id);

			return ResponseEntity.ok(new ApiResponse("success", "Banner image deleted successfully", null));
		} catch (FileStorageException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "FileStorage error: " + e.getMessage(), null));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(new ApiResponse("error", "Deletion failed: " + e.getMessage(), null));
		}

	}

	// Approve Status

	@PostMapping("/updateServiceProviderStatus")
	public ResponseEntity<ApiResponse> updateServiceProviderStatus(@RequestParam Long id) {
		try {
			Optional<ServiceProvider> serviceProviderOpt = serviceProviderService.findById(id);
			if (serviceProviderOpt.isPresent()) {
				ServiceProvider serviceProvider = serviceProviderOpt.get();
				serviceProvider.setFlag(true);
				serviceProviderService.save(serviceProvider);
				return ResponseEntity.ok(new ApiResponse("success", "Service Provider Approve successfully!", null));
			}
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiResponse("error", "Service Provider not found!", null));

		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
		}
	}

	@PostMapping("/updateSellerStatus")
	public ResponseEntity<ApiResponse> updateSellerStatus(@RequestParam Long id) {
		try {
			Optional<Seller> sellerOpt = sellerService.findById(id);
			if (sellerOpt.isPresent()) {
				Seller seller = sellerOpt.get();
				seller.setFlag(true);
				sellerService.save(seller);
				return ResponseEntity.ok(new ApiResponse("success", "Seller Approve successfully!", null));
			}
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiResponse("error", "Seller not found!", null));

		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
		}
	}

	@PostMapping("/updateManufacturerStatus")
	public ResponseEntity<ApiResponse> updateManufacturerStatus(@RequestParam Long id) {
		try {
			Optional<Manufacturer> manufacturerOpt = manufacturerService.findById(id);
			if (manufacturerOpt.isPresent()) {
				Manufacturer manufacturer = manufacturerOpt.get();
				manufacturer.setFlag(true);
				manufacturerService.save(manufacturer);
				return ResponseEntity.ok(new ApiResponse("success", "Manufacturer Approve successfully!", null));
			}
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiResponse("error", "Manufacturer not found!", null));

		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
		}
	}

	@GetMapping("/getStatusCountsOnDashboard")
	public ResponseEntity<ApiResponse> getStatusCounts() {
		try {
			Map<String, Object> counts = new HashMap<>();

			// Customer count
			long totalCustomer = customerService.count();
			counts.put("totalCustomer", totalCustomer);

			// Service Provider counts
			long totalServiceProviders = serviceProviderService.count();
			long activeServiceProviders = serviceProviderService.countByFlag(true);
			long inactiveServiceProviders = totalServiceProviders - activeServiceProviders;

			counts.put("totalServiceProviders", totalServiceProviders);
			counts.put("activeServiceProviders", activeServiceProviders);
			counts.put("inactiveServiceProviders", inactiveServiceProviders);

			// Seller counts
			long totalSellers = sellerService.count();
			long activeSellers = sellerService.countByFlag(true);
			long inactiveSellers = totalSellers - activeSellers;

			counts.put("totalSellers", totalSellers);
			counts.put("activeSellers", activeSellers);
			counts.put("inactiveSellers", inactiveSellers);

			// Manufacturer counts
			long totalManufacturers = manufacturerService.count();
			long activeManufacturers = manufacturerService.countByFlag(true);
			long inactiveManufacturers = totalManufacturers - activeManufacturers;

			counts.put("totalManufacturers", totalManufacturers);
			counts.put("activeManufacturers", activeManufacturers);
			counts.put("inactiveManufacturers", inactiveManufacturers);

			return ResponseEntity
					.ok(new ApiResponse("success", "Dashboard status counts retrieved successfully", counts));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
		}
	}

	// MemberServiceMaster endpoints
	@PostMapping("/saveSpecificRegistrationMaster")
	public ResponseEntity<ApiResponse> saveSpecificRegistrationMaster(@RequestBody SpecificRegistrationMaster entity) {
		try {
			// Validate input
			if (entity.getMembershipType() == null || entity.getMembershipType().isEmpty()) {
				return ResponseEntity.status(HttpStatus.BAD_REQUEST)
						.body(new ApiResponse("error", "Membership type cannot be null or empty.", null));
			}

			// Save entity
			SpecificRegistrationMaster savedEntity = userService.saveSpecificRegistrationMaster(entity);
			return ResponseEntity
					.ok(new ApiResponse("success", "Member Service Master saved successfully.", savedEntity));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
		}

	}

	@GetMapping("/getSpecificRegistrationByService/{serviceId}")
	public ResponseEntity<ApiResponse> getSpecificRegistrationByService(@PathVariable Long serviceId) {
		try {
			List<SpecificRegistrationMaster> spRg = userService.findspRgByServiceOrConsultantForId(serviceId);

			// Convert to DTO
			List<SpecificRegistrationDTO> spRgsDTOList = spRg.stream().map(SpecificRegistrationDTO::new)
					.collect(Collectors.toList());

			return ResponseEntity
					.ok(new ApiResponse("success", "Sp-Registartion retrieved successfully", spRgsDTOList));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to retrieve sp-Registartion", null));
		}

	}

	@DeleteMapping("/deleteSpecificRegistrationMaster/{id}")
	public ResponseEntity<ApiResponse> deleteSpecificRegistrationMaster(@PathVariable Long id) {
		try {
			// Delete entity
			userService.deleteSpecificRegistrationMaster(id);
			Map<String, Long> responseData = new HashMap<>();
			responseData.put("deletedId", id);
			return ResponseEntity
					.ok(new ApiResponse("success", "Member Service Master deleted successfully.", responseData));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
		}
	}

	@GetMapping("/getSpecificRegistrationMaster")
	public ResponseEntity<ApiResponse> getAllSpecificRegistrationMaster() {
		try {
			// Retrieve all entities
			List<SpecificRegistrationMaster> entities = userService.getAllSpecificRegistrationMaster();
			if (entities.isEmpty()) {
				return ResponseEntity.status(HttpStatus.NO_CONTENT)
						.body(new ApiResponse("success", "No Member Service Masters found.", null));
			}
			return ResponseEntity
					.ok(new ApiResponse("success", "Member Service Masters retrieved successfully.", entities));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
		}
	}

	// Qualification endpoints
	@PostMapping("/saveQualification")
	public ResponseEntity<ApiResponse> saveQualification(@RequestBody Qualification entity) {
		try {
			// Validate input
			if (entity.getQualificationName() == null || entity.getQualificationName().isEmpty()) {
				return ResponseEntity.status(HttpStatus.BAD_REQUEST)
						.body(new ApiResponse("error", "Qualification name cannot be null or empty.", null));
			}

			// Save entity
			Qualification savedEntity = userService.saveQualification(entity);
			return ResponseEntity.ok(new ApiResponse("success", "Qualification saved successfully.", savedEntity));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
		}
	}

	@DeleteMapping("/deleteQualification/{id}")
	public ResponseEntity<ApiResponse> deleteQualification(@PathVariable Long id) {
		try {
			// Delete entity
			userService.deleteQualification(id);
			Map<String, Long> responseData = new HashMap<>();
			responseData.put("deletedId", id);
			return ResponseEntity.ok(new ApiResponse("success", "Qualification deleted successfully.", responseData));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
		}
	}

	@GetMapping("/getQualification")
	public ResponseEntity<ApiResponse> getAllQualifications() {
		try {
			// Retrieve all entities
			List<Qualification> entities = userService.getAllQualifications();
			if (entities.isEmpty()) {
				return ResponseEntity.status(HttpStatus.NO_CONTENT)
						.body(new ApiResponse("success", "No qualifications found.", null));
			}
			return ResponseEntity.ok(new ApiResponse("success", "Qualifications retrieved successfully.", entities));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
		}
	}

	// SellerType endpoints
	@PostMapping("/saveSellerType")
	public ResponseEntity<ApiResponse> saveSellerType(@RequestBody SellerType entity) {
		try {
			// Validate input
			if (entity.getSellerType() == null || entity.getSellerType().isEmpty()) {
				return ResponseEntity.status(HttpStatus.BAD_REQUEST)
						.body(new ApiResponse("error", "Seller Type cannot be null or empty.", null));
			}

			// Save entity
			SellerType savedEntity = userService.saveSellerType(entity);
			return ResponseEntity.ok(new ApiResponse("success", "Seller Type saved successfully.", savedEntity));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
		}
	}

	@DeleteMapping("/deleteSellerType/{id}")
	public ResponseEntity<ApiResponse> deleteSellerType(@PathVariable Long id) {
		try {
			// Delete entity
			userService.deleteSellerType(id);
			Map<String, Long> responseData = new HashMap<>();
			responseData.put("deletedId", id);
			return ResponseEntity.ok(new ApiResponse("success", "Seller Type deleted successfully.", responseData));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
		}
	}

	@GetMapping("/getSellerType")
	public ResponseEntity<ApiResponse> getAllSellerTypes() {
		try {
			// Retrieve all entities
			List<SellerType> entities = userService.getAllSellerTypes();
			if (entities.isEmpty()) {
				return ResponseEntity.status(HttpStatus.NO_CONTENT)
						.body(new ApiResponse("success", "No Seller Types found.", null));
			}
			return ResponseEntity.ok(new ApiResponse("success", "Seller Types retrieved successfully.", entities));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
		}
	}

	// Master

	@PostMapping("/saveTypeOfProfession")
	public ResponseEntity<ApiResponse> addType(@RequestBody TypeOfProfession type) {
		try {
			TypeOfProfession savedType = userService.saveTypeOfProfession(type);
			return ResponseEntity.ok(new ApiResponse("success", "Type of Profession added successfully", savedType));
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(new ApiResponse("error", "Failed to add Type of Profession", null));
		}
	}

	@GetMapping("/getAllTypeOfProfession")
	public ResponseEntity<ApiResponse> getAllTypes() {
		try {
			List<TypeOfProfessionDTO> types = userService.getAllTypeOfProfession();
			return ResponseEntity.ok(new ApiResponse("success", "Fetched all Type of Professions", types));
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(new ApiResponse("error", "Failed to fetch data", null));
		}
	}

	@DeleteMapping("/deleteTypeOfProfessionById/{id}")
	public ResponseEntity<ApiResponse> deleteType(@PathVariable Long id) {
		try {
			userService.deleteTypeOfProfessionById(id);
			return ResponseEntity.ok(new ApiResponse("success", "Deleted successfully", null));
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(new ApiResponse("error", "Deletion failed", null));
		}
	}

	@PostMapping("/saveServiceOrConsultantFor")
	public ResponseEntity<?> addServiceOrConsultantFor(
	        @RequestParam("serviceOrConsultantFor") String serviceOrConsultantFor,
	        @RequestParam("typeOfProfessionId") Long typeOfProfessionId,
	        @RequestParam("image") MultipartFile file) throws IOException {

	    try {
	        // Validate file
	        if (file == null || file.isEmpty()) {
	            return ResponseEntity.badRequest()
	                    .body(new ApiResponse("error", "No image file uploaded", null));
	        }

	        // Validate profession type
	        Optional<TypeOfProfession> typeOpt = typeOfProfessionRepository.findById(typeOfProfessionId);
	        if (!typeOpt.isPresent()) {
	            return ResponseEntity.badRequest()
	                    .body(new ApiResponse("error", "Invalid TypeOfProfession ID", null));
	        }

	        // Generate unique filename
	        String fileName = fileStorageService.generateUniqueFilename(file.getOriginalFilename(), "Provider");

	        // Store file
	        String storedFileName = fileStorageService.storeFile(file, fileName);

	        // Save entity to DB
	        ServiceOrConsultantFor service = new ServiceOrConsultantFor();
	        service.setProviderFor(serviceOrConsultantFor);
	        service.setTypeOfProfession(typeOpt.get());
	        service.setImage(storedFileName);

	        ServiceOrConsultantFor savedService = userService.saveServiceOrConsultantFor(service);

	        // Return success response
	        return ResponseEntity.ok(new ApiResponse("success", "Provider For saved successfully", savedService));

	    } catch (Exception e) {
	        return ResponseEntity.badRequest()
	                .body(new ApiResponse("error", "Failed to save Provider For", e.getMessage()));
	    }
	}


	@GetMapping("/getAllServiceOrConsultantFor")

	public ResponseEntity<ApiResponse> getAllServiceOrConsultantFor() {
		List<ServiceOrConsultantFor> services = userService.getAllServiceOrConsultantFor();

		List<Map<String, Object>> responseList = services.stream().map(service -> {
			Map<String, Object> serviceData = new HashMap<>();
			serviceData.put("id", service.getId());
			serviceData.put("providerFor", service.getProviderFor());
			serviceData.put("image", service.getImage());

			// Include TypeOfProfession details
			if (service.getTypeOfProfession() != null) {
				serviceData.put("typeOfProfession", service.getTypeOfProfession().getTypeOfProfession());
			} else {
				serviceData.put("typeOfProfession", null);
			}

			return serviceData;
		}).collect(Collectors.toList());

		return ResponseEntity
				.ok(new ApiResponse("success", "ServiceOrConsultantFor retrieved successfully", responseList));
	}

	@GetMapping("/getAllServiceOrConsultantForByProfession/{typeOfProfessionId}")
	public ResponseEntity<ApiResponse> getServicesByProfession(@PathVariable Long typeOfProfessionId) {
		try {
			List<ServiceOrConsultantFor> services = userService.findByTypeOfProfessionId(typeOfProfessionId);
			return ResponseEntity.ok(new ApiResponse("success", "Provider For retrieved successfully", services));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to retrieve services", null));
		}
	}

	@DeleteMapping("/deleteServiceOrConsultantForById/{id}")
	public ResponseEntity<ApiResponse> deleteServiceOrConsultantForById(@PathVariable Long id) {
		try {
			userService.deleteServiceOrConsultantForById(id);
			return ResponseEntity.ok(new ApiResponse("success", "ServiceOrConsultantFor deleted successfully", null));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to delete ServiceOrConsultantFor", null));
		}
	}

	@PostMapping("/saveSkills")
	public ResponseEntity<ApiResponse> saveSkill(@RequestBody Skills skill) {
		try {
			Skills savedSkill = userService.saveSkill(skill);
			return ResponseEntity.ok(new ApiResponse("success", "Skill saved successfully", savedSkill));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to save skill", null));
		}
	}

	@GetMapping("/getAllSkills")
	public ResponseEntity<ApiResponse> getAllSkills() {
		try {
			List<SkillsDTO> skills = userService.getAllSkills();
			return ResponseEntity.ok(new ApiResponse("success", "Skills retrieved successfully", skills));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to retrieve skills", null));
		}
	}

	@GetMapping("/getSkillsByService/{serviceId}")
	public ResponseEntity<ApiResponse> getSkillsByService(@PathVariable Long serviceId) {
		try {
			List<Skills> skills = userService.findByServiceOrConsultantForId(serviceId);

			// Convert to DTO
			List<SkillsDTO> skillsDTOList = skills.stream().map(SkillsDTO::new).collect(Collectors.toList());

			return ResponseEntity.ok(new ApiResponse("success", "Skills retrieved successfully", skillsDTOList));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to retrieve skills", null));
		}
	}

	@DeleteMapping("/deleteSkillById/{id}")
	public ResponseEntity<ApiResponse> deleteSkillById(@PathVariable Long id) {
		try {
			userService.deleteSkillById(id);
			return ResponseEntity.ok(new ApiResponse("success", "Skill deleted successfully", null));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to delete skill", null));
		}
	}

	@PostMapping("/saveExpertise")
	public ResponseEntity<ApiResponse> saveExpertise(@RequestBody Expertise expertise) {
		try {
			Expertise savedExpertise = userService.saveExpertise(expertise);
			return ResponseEntity.ok(new ApiResponse("success", "Expertise saved successfully", savedExpertise));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to save skill", null));
		}
	}

	@GetMapping("/getAllExpertise")
	public ResponseEntity<ApiResponse> getAllExpertise() {
		try {
			List<ExpertiseDTO> Expertise = userService.getAllExpertise();
			return ResponseEntity.ok(new ApiResponse("success", "Expertise retrieved successfully", Expertise));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to retrieve Expertise", null));
		}
	}

	@GetMapping("/getExpertiseByService/{serviceId}")
	public ResponseEntity<ApiResponse> getExpertiseByService(@PathVariable Long serviceId) {
		try {
			List<Expertise> expertise = userService.findByServiceId(serviceId);

			List<ExpertiseDTO> expertiseDTOList = expertise.stream().map(ExpertiseDTO::new)
					.collect(Collectors.toList());
			return ResponseEntity.ok(new ApiResponse("success", "Expertise retrieved successfully", expertiseDTOList));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to retrieve Expertise", null));
		}
	}

	@DeleteMapping("/deleteExpertiseById/{id}")
	public ResponseEntity<ApiResponse> deleteExpertiseById(@PathVariable Long id) {
		try {
			userService.deleteExpertiseById(id);
			return ResponseEntity.ok(new ApiResponse("success", "Skill deleted successfully", null));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to delete skill", null));
		}
	}

	// Helper method to handle duplicate filenames
	private String addCounterToFilename(String filename, int counter) {
		int dotIndex = filename.lastIndexOf(".");
		if (dotIndex == -1) {
			return filename + "_" + counter; // No file extension
		}
		String name = filename.substring(0, dotIndex);
		String extension = filename.substring(dotIndex);
		return name + "_" + counter + extension;
	}

	@PostMapping("/saveMembership")
	public ResponseEntity<ApiResponse> saveMemberShip(@RequestBody MemberShip membership) {
		try {
			MemberShip savedmember = userService.saveMembership(membership);
			return ResponseEntity.ok(new ApiResponse("success", "MemberShip saved successfully", savedmember));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to save MemberShip", null));
		}
	}

	@GetMapping("/getAllMemberShip")
	public ResponseEntity<ApiResponse> getAllMemberShip() {
		try {
			List<MembershipDTO> member = userService.getAllMemberShip();
			return ResponseEntity.ok(new ApiResponse("success", "Membership retrieved successfully", member));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to retrieve Membership", null));
		}
	}

	@DeleteMapping("/deleteMembershipById/{id}")
	public ResponseEntity<ApiResponse> deleteMemberShipById(@PathVariable Long id) {
		try {
			userService.deleteMembershipById(id);
			return ResponseEntity.ok(new ApiResponse("success", "Membership deleted successfully", null));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to delete membership", null));
		}
	}

	@PostMapping("/saveWorkIsFor")
	public ResponseEntity<ApiResponse> saveWorkIsFor(@RequestBody WorkIsFor workisfor) {
		try {
			WorkIsFor savedWorkIsFor = userService.saveWorkIsFor(workisfor);
			return ResponseEntity.ok(new ApiResponse("success", "Work Is For saved successfully", savedWorkIsFor));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to save Work Is For", null));
		}
	}

	@GetMapping("/getAllWorkIsFor")
	public ResponseEntity<ApiResponse> getAllWorkIsFor() {
		try {
			List<WorkIsForDTO> work = userService.getAllWorkIsFor();
			return ResponseEntity.ok(new ApiResponse("success", "Work Is For retrieved successfully", work));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to retrieve Work Is For", null));
		}
	}

	@GetMapping("/getworkIsForbyProviderFor/{providerFor}")
	public ResponseEntity<ApiResponse> getByProfessionWorkIsFor(@PathVariable String providerFor) {
		List<WorkIsFor> result = userService.getAllForProfessionWorkIsFor(providerFor);

		if (result.isEmpty()) {
			return ResponseEntity.status(404)
					.body(new ApiResponse("error", "No data found for providerFor: " + providerFor, null));
		}

		return ResponseEntity
				.ok(new ApiResponse("success", "Data fetched successfully for providerFor: " + providerFor, result));
	}

	@DeleteMapping("/deleteWorkIsForById/{id}")
	public ResponseEntity<ApiResponse> deleteWorkIsForById(@PathVariable Long id) {
		try {
			userService.deleteWorkIsForById(id);
			return ResponseEntity.ok(new ApiResponse("success", "Work Is For deleted successfully", null));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to delete Work Is For", null));
		}
	}

	@PostMapping("/saveInstallationWork")
	public ResponseEntity<ApiResponse> saveInstallationWork(@RequestBody InstallationWork installationWork) {
		try {
			InstallationWork savedInstallationWork = userService.saveInstallationWork(installationWork);
			return ResponseEntity
					.ok(new ApiResponse("success", "Installation Work saved successfully", savedInstallationWork));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to save Installation Work", null));
		}
	}

	@GetMapping("/getAllInstallmentWork")
	public ResponseEntity<ApiResponse> getAllInstallmentWork() {
		try {
			List<InstallationWorkDTO> installment = userService.getAllInstallmentWork();
			return ResponseEntity
					.ok(new ApiResponse("success", "Installment Work retrieved successfully", installment));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to retrieve Installment Work", null));
		}
	}

	@GetMapping("/getInstallmentWorkbyProviderFor/{providerFor}")
	public ResponseEntity<ApiResponse> getByProfessionInstallmentWork(@PathVariable String providerFor) {
		List<InstallationWork> result = userService.getAllForProfessionInstallmentWork(providerFor);

		if (result.isEmpty()) {
			return ResponseEntity.status(404)
					.body(new ApiResponse("error", "No data found for providerFor: " + providerFor, null));
		}

		return ResponseEntity
				.ok(new ApiResponse("success", "Data fetched successfully for providerFor: " + providerFor, result));
	}

	@DeleteMapping("/deleteInstallmentWorkById/{id}")
	public ResponseEntity<ApiResponse> deleteInstallmentWorkById(@PathVariable Long id) {
		try {
			userService.deleteInstallmentWorkById(id);
			return ResponseEntity.ok(new ApiResponse("success", "Installment Work deleted successfully", null));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to delete Installment Work", null));
		}
	}

	@PostMapping("/saveRepairingWork")
	public ResponseEntity<ApiResponse> saveRepairingWork(@RequestBody RepairingWork repairingWork) {
		try {
			RepairingWork savedRepairingWork = userService.saveRepairingWork(repairingWork);
			return ResponseEntity
					.ok(new ApiResponse("success", "Repairing Work saved successfully", savedRepairingWork));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to save Repairing Work", null));
		}
	}

	@GetMapping("/getAllRepairingWork")
	public ResponseEntity<ApiResponse> getAllRepairingWork() {
		try {
			List<RepairingWorkDTO> repairing = userService.getAllRepairingWork();
			return ResponseEntity.ok(new ApiResponse("success", "Repairing Work retrieved successfully", repairing));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to retrieve Repairing Work", null));
		}
	}

	@GetMapping("/getRepairingWorkbyProviderFor/{providerFor}")
	public ResponseEntity<ApiResponse> getByProfessionRepairingWork(@PathVariable String providerFor) {
		List<RepairingWork> result = userService.getAllForProfessionRepairingWork(providerFor);

		if (result.isEmpty()) {
			return ResponseEntity.status(404)
					.body(new ApiResponse("error", "No data found for providerFor: " + providerFor, null));
		}

		return ResponseEntity
				.ok(new ApiResponse("success", "Data fetched successfully for providerFor: " + providerFor, result));
	}

	@DeleteMapping("/deleteRepairingWorkById/{id}")
	public ResponseEntity<ApiResponse> deleteRepairingWorkById(@PathVariable Long id) {
		try {
			userService.deleteRepairingWorkById(id);
			return ResponseEntity.ok(new ApiResponse("success", "Repairing Work deleted successfully", null));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to delete Repairing Work", null));
		}
	}

	@PostMapping("/saveConsultancy")
	public ResponseEntity<ApiResponse> saveConsultancy(@RequestBody Consultancy consultancy) {
		try {
			Consultancy savedConsultancy = userService.saveConsultancy(consultancy);
			return ResponseEntity.ok(new ApiResponse("success", "Consultancy saved successfully", savedConsultancy));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to save Consultancy", null));
		}
	}

	@GetMapping("/getAllConsultancy")
	public ResponseEntity<ApiResponse> getAllConsultancy() {
		try {
			List<ConsultancyDTO> consultant = userService.getAllConsultancy();
			return ResponseEntity.ok(new ApiResponse("success", "Consultancy retrieved successfully", consultant));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to retrieve Consultancy", null));
		}
	}

	@GetMapping("/getConsultancybyProviderFor/{providerFor}")
	public ResponseEntity<ApiResponse> getByProfessionConsultancy(@PathVariable String providerFor) {
		List<Consultancy> result = userService.getAllForProfessionConsultancy(providerFor);

		if (result.isEmpty()) {
			return ResponseEntity.status(404)
					.body(new ApiResponse("error", "No data found for providerFor: " + providerFor, null));
		}

		return ResponseEntity
				.ok(new ApiResponse("success", "Data fetched successfully for providerFor: " + providerFor, result));
	}

	@DeleteMapping("/deleteConsultancyById/{id}")
	public ResponseEntity<ApiResponse> deleteConsultancyById(@PathVariable Long id) {
		try {
			userService.deleteConsultancyById(id);
			return ResponseEntity.ok(new ApiResponse("success", "Consultancy deleted successfully", null));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to delete Consultancy", null));
		}
	}
}
