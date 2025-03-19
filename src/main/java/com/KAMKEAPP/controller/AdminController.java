package com.KAMKEAPP.controller;

import java.awt.PageAttributes.MediaType;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletResponse;
import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.model.Banner;
import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.SpecificRegistrationMaster;
import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.Qualification;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.SellerType;
import com.KAMKEAPP.model.ServiceCategory;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import com.KAMKEAPP.service.UserService;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminController {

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
	private UserService userService;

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

	// Delete
	// DELETE Seller
	@DeleteMapping("/deleteSeller/{id}")
	@Transactional
	public ResponseEntity<ApiResponse> deleteSeller(@PathVariable Long id) {
		Optional<Seller> seller = sellerService.findById(id);

		if (seller.isPresent()) {
			try {
				Seller slr = seller.get();
				sellerService.deleteSeller(id);
				userService.deleteByUsernameAndRole(slr.getUsername(), Role.SELLER);

				return ResponseEntity.ok(new ApiResponse("success", "Seller deleted successfully!", null));
			} catch (Exception e) {
				return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
						.body(new ApiResponse("error", "Error deleting seller: " + e.getMessage(), null));
			}
		}
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("error", "Seller not found!", null));
	}

	// DELETE Manufacturer
	@DeleteMapping("/deleteManufacturer/{id}")
	@Transactional
	public ResponseEntity<ApiResponse> deleteManufacturer(@PathVariable Long id) {
		Optional<Manufacturer> manufacturer = manufacturerService.findById(id);

		if (manufacturer.isPresent()) {
			try {
				Manufacturer mfg = manufacturer.get();
				manufacturerService.deleteManufacturer(id);
				userService.deleteByUsernameAndRole(mfg.getUsername(), Role.MANUFACTURER); // Pass the correct role

				return ResponseEntity.ok(new ApiResponse("success", "Manufacturer deleted successfully!", null));
			} catch (Exception e) {
				return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
						.body(new ApiResponse("error", "Error deleting manufacturer: " + e.getMessage(), null));
			}
		}
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(new ApiResponse("error", "Manufacturer not found!", null));
	}

	// DELETE Customer
	@DeleteMapping("/deleteCustomer/{id}")
	@Transactional
	public ResponseEntity<ApiResponse> deleteCustomer(@PathVariable Long id) {
		Optional<Customer> customer = customerService.findById(id);
		if (customer.isPresent()) {
			try {
				Customer cst = customer.get();
				customerService.deleteCustomer(id);
				userService.deleteByUsernameAndRole(cst.getUsername(), Role.CUSTOMER);

				return ResponseEntity.ok(new ApiResponse("success", "Customer deleted successfully!", null));
			} catch (Exception e) {
				return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
						.body(new ApiResponse("error", "Error deleting Customer: " + e.getMessage(), null));
			}
		}
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("error", "Customer not found!", null));
	}

	// DELETE Provider
	@DeleteMapping("/deleteProvider/{id}")
	@Transactional
	public ResponseEntity<ApiResponse> deleteProvider(@PathVariable Long id) {
		Optional<ServiceProvider> provider = serviceProviderService.findById(id);
		if (provider.isPresent()) {
			try {
				ServiceProvider pvd = provider.get();
				serviceProviderService.deleteServiceProvider(id);
				userService.deleteByUsernameAndRole(pvd.getUsername(), Role.SERVICE_PROVIDER);

				return ResponseEntity.ok(new ApiResponse("success", "Provider deleted successfully!", null));
			} catch (Exception e) {
				return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
						.body(new ApiResponse("error", "Error deleting Provider: " + e.getMessage(), null));
			}
		}
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("error", "Provider not found!", null));
	}

	// Get All

	@GetMapping("/getAllCustomers")
	public ApiResponse getAllCustomers() {
		List<Customer> customers = customerService.getAllCustomers();
		return customers != null && !customers.isEmpty()
				? new ApiResponse("success", "Customers retrieved successfully.", customers)
				: new ApiResponse("failure", "No customers found.", null);
	}

	@GetMapping("/getAllServiceProviders")
	public ApiResponse getAllServiceProviders() {
		List<ServiceProvider> providers = serviceProviderService.getAllServiceProviders();
		return providers != null && !providers.isEmpty()
				? new ApiResponse("success", "Service providers retrieved successfully.", providers)
				: new ApiResponse("failure", "No service providers found.", null);
	}

	@GetMapping("/getAllSellers")
	public ApiResponse getAllSellers() {
		List<Seller> sellers = sellerService.getAllSellers();
		return sellers != null && !sellers.isEmpty()
				? new ApiResponse("success", "Sellers retrieved successfully.", sellers)
				: new ApiResponse("failure", "No sellers found.", null);
	}

	@GetMapping("/getAllManufacturers")
	public ApiResponse getAllManufacturers() {
		List<Manufacturer> manufacturers = manufacturerService.getAllManufacturers();
		return manufacturers != null && !manufacturers.isEmpty()
				? new ApiResponse("success", "Manufacturers retrieved successfully.", manufacturers)
				: new ApiResponse("failure", "No manufacturers found.", null);
	}

	// Pending Providers

	@GetMapping("/getUnverifiedServiceProviders")
	public ResponseEntity<ApiResponse> getUnverifiedServiceProviders() {
		List<ServiceProvider> unverifiedProviders = serviceProviderService.getServiceProvidersByFlag(false);

		return unverifiedProviders != null && !unverifiedProviders.isEmpty()
				? ResponseEntity.ok(new ApiResponse("success", "Unverified service providers retrieved successfully.",
						unverifiedProviders))
				: ResponseEntity.ok(new ApiResponse("failure", "No unverified service providers found.", null));
	}

	@GetMapping("/getVerifiedServiceProviders")
	public ResponseEntity<ApiResponse> getVerifiedServiceProviders() {
		List<ServiceProvider> verifiedProviders = serviceProviderService.getServiceProvidersByFlag(true);

		return verifiedProviders != null && !verifiedProviders.isEmpty()
				? ResponseEntity.ok(new ApiResponse("success", "Verified service providers retrieved successfully.",
						verifiedProviders))
				: ResponseEntity.ok(new ApiResponse("failure", "No Verified service providers found.", null));
	}

	// Banner Image
	@PostMapping("/saveBannerImage")
	public ResponseEntity<Map<String, Object>> uploadFile(@RequestParam("image") MultipartFile file) {
		Map<String, Object> response = new HashMap<>();

		if (file.isEmpty()) {
			response.put("status", "error");
			response.put("message", "File is empty");
			return ResponseEntity.badRequest().body(response);
		}

		try {
			String filePath = userService.saveBannerImage(file, uploadDirectory);
			response.put("status", "success");
			response.put("message", "File uploaded successfully");
			response.put("filePath", filePath);
			return ResponseEntity.ok(response);

		} catch (IOException e) {
			response.put("status", "error");
			response.put("message", "File upload failed: " + e.getMessage());
			return ResponseEntity.internalServerError().body(response);
		}
	}

	@GetMapping("/getAllBannerImages")
	public ResponseEntity<?> getAllBannerImages() {
		// Retrieve all BannerImages entities from the database
		List<Banner> bannerImagesList = userService.findAll();

		// Map each BannerImages entity to a response object containing id and images as
		// a single string
		List<Map<String, Object>> data = new ArrayList<>();
		for (Banner bannerImages : bannerImagesList) {
			if (bannerImages.getImage() != null && !bannerImages.getImage().isEmpty()) {
				Map<String, Object> bannerImageData = new HashMap<>();
				bannerImageData.put("id", bannerImages.getId());
				bannerImageData.put("bannerImages", bannerImages.getImage()); // Comma-separated string of images
				data.add(bannerImageData);
			}
		}

		// Create a response object
		Map<String, Object> response = new HashMap<>();
		response.put("status", "success");
		response.put("message", "Banner images retrieved successfully");
		response.put("data", data);

		// Return the response with OK status
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	@PostMapping("/deleteBannerImage")
	public ResponseEntity<?> deleteBannerImage1(@RequestParam Long id) {
		// Check if the BannerImages entity with the given ID exists
		if (!userService.existsById(id)) {
			Map<String, Object> errorResponse = new HashMap<>();
			errorResponse.put("status", "error");
			errorResponse.put("message", "Banner image not found with ID: " + id);
			errorResponse.put("data", null);
			return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
		}

		// Retrieve the BannerImages entity
		Banner bannerImages = userService.findBannerImageById(id);

		// Split the bannerImages string and delete each file
		String[] bannerImagesArray = bannerImages.getImage().split(",");
		for (String bannerImageName : bannerImagesArray) {
			try {
				Path filePath = Paths.get(uploadDirectory + bannerImageName);
				Files.deleteIfExists(filePath);
			} catch (IOException e) {
				Map<String, Object> errorResponse = new HashMap<>();
				errorResponse.put("status", "error");
				errorResponse.put("message", "Failed to delete photo: " + e.getMessage());
				errorResponse.put("data", null);
				return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
			}
		}

		// Delete the BannerImages entity from the database
		userService.deleteById(id);

		// Create a success response
		Map<String, Object> successResponse = new HashMap<>();
		successResponse.put("status", "success");
		successResponse.put("message", "Banner image deleted successfully");
		successResponse.put("data", null);

		return new ResponseEntity<>(successResponse, HttpStatus.OK);
	}
    //Approve Status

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
            
            //Customer count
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

            return ResponseEntity.ok(new ApiResponse("success", "Dashboard status counts retrieved successfully", counts));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }

    
    
 // MemberServiceMaster endpoints
    @PostMapping("/specificRegistrationMaster")
    public ResponseEntity<ApiResponse> saveSpecificRegistrationMaster(@RequestBody SpecificRegistrationMaster entity) {
        try {
            // Validate the input entity (if needed)
            if (entity.getMembershipType() == null || entity.getMembershipType().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ApiResponse("error", "Membership type cannot be null or empty.", null));
            }

            // Save the entity
            SpecificRegistrationMaster savedEntity = userService.saveSpecificRegistrationMaster(entity);

            // Return success response
            return ResponseEntity.ok(new ApiResponse("success", "Member Service Master saved successfully.", savedEntity));
        } catch (Exception e) {
            // Handle unexpected exceptions
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }

    @DeleteMapping("/specificRegistrationMaster/{id}")
    public ResponseEntity<ApiResponse> deleteSpecificRegistrationMaster(@PathVariable Long id) {
        try {
            // Check if the entity exists
            Optional<SpecificRegistrationMaster> entityOpt = userService.getSpecificRegistrationMasterById(id);
            if (entityOpt.isPresent()) {
                // Delete the entity
                userService.deleteSpecificRegistrationMaster(id);

                // Prepare response data
                Map<String, Long> responseData = new HashMap<>();
                responseData.put("deletedId", id);

                // Return success response
                return ResponseEntity.ok(new ApiResponse("success", "Member Service Master deleted successfully.", responseData));
            }

            // If entity not found, return 404
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("error", "Member Service Master not found!", null));
        } catch (Exception e) {
            // Handle unexpected exceptions
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }
    
    @GetMapping("/specificRegistrationMasters")
    public ResponseEntity<ApiResponse> getAllSpecificRegistrationMaster() {
        try {
            // Retrieve all entities
            List<SpecificRegistrationMaster> entities = userService.getAllSpecificRegistrationMaster();

            // Check if the list is empty
            if (entities.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body(new ApiResponse("success", "No Member Service Masters found.", null));
            }

            // Return success response with data
            return ResponseEntity.ok(new ApiResponse("success", "Member Service Masters retrieved successfully.", entities));
        } catch (Exception e) {
            // Handle unexpected exceptions
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }



    // Qualification endpoints
    @PostMapping("/qualification")
    public ResponseEntity<ApiResponse> saveQualification(@RequestBody Qualification entity) {
        try {
            // Validate the input
            if (entity.getQualificationName() == null || entity.getQualificationName().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ApiResponse("error", "Qualification name cannot be null or empty.", null));
            }

            // Save the entity
            Qualification savedEntity = userService.saveQualification(entity);

            // Return success response
            return ResponseEntity.ok(new ApiResponse("success", "Qualification saved successfully.", savedEntity));
        } catch (Exception e) {
            // Handle unexpected exceptions
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }

    @DeleteMapping("/qualification/{id}")
    public ResponseEntity<ApiResponse> deleteQualification(@PathVariable Long id) {
        try {
            // Check if the entity exists
            Optional<Qualification> entityOpt = userService.getQualificationById(id);
            if (entityOpt.isPresent()) {
                // Delete the entity
                userService.deleteQualification(id);

                // Prepare response data
                Map<String, Long> responseData = new HashMap<>();
                responseData.put("deletedId", id);

                // Return success response
                return ResponseEntity.ok(new ApiResponse("success", "Qualification deleted successfully.", responseData));
            }

            // If entity not found, return 404
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("error", "Qualification not found!", null));
        } catch (Exception e) {
            // Handle unexpected exceptions
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }

    @GetMapping("/qualifications")
    public ResponseEntity<ApiResponse> getAllQualifications() {
        try {
            // Retrieve all entities
            List<Qualification> entities = userService.getAllQualifications();

            // Check if the list is empty
            if (entities.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body(new ApiResponse("success", "No qualifications found.", null));
            }

            // Return success response with data
            return ResponseEntity.ok(new ApiResponse("success", "Qualifications retrieved successfully.", entities));
        } catch (Exception e) {
            // Handle unexpected exceptions
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }
   
    
    // SellerType endpoints
    @PostMapping("/sellerType")
    public ResponseEntity<ApiResponse> saveSellerType(@RequestBody SellerType entity) {
        try {
            // Validate the input
            if (entity.getSellerType() == null || entity.getSellerType().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ApiResponse("error", "Seller Type cannot be null or empty.", null));
            }

            // Save the entity
            SellerType savedEntity = userService.saveSellerType(entity);

            // Return success response
            return ResponseEntity.ok(new ApiResponse("success", "Seller Type saved successfully.", savedEntity));
        } catch (Exception e) {
            // Handle unexpected exceptions
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }
    
    @DeleteMapping("/sellerType/{id}")
    public ResponseEntity<ApiResponse> deleteSellerType(@PathVariable Long id) {
        try {
            // Check if the entity exists
            Optional<SellerType> entityOpt = userService.getSellerTypeById(id);
            if (entityOpt.isPresent()) {
                // Delete the entity
                userService.deleteSellerType(id);

                // Prepare response data
                Map<String, Long> responseData = new HashMap<>();
                responseData.put("deletedId", id);

                // Return success response
                return ResponseEntity.ok(new ApiResponse("success", "Seller Type deleted successfully.", responseData));
            }

            // If entity not found, return 404
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("error", "Seller Type not found!", null));
        } catch (Exception e) {
            // Handle unexpected exceptions
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }
    
    @GetMapping("/sellerTypes")
    public ResponseEntity<ApiResponse> getAllSellerTypes() {
        try {
            // Retrieve all entities
            List<SellerType> entities = userService.getAllSellerTypes();

            // Check if the list is empty
            if (entities.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body(new ApiResponse("success", "No Seller Types found.", null));
            }

            // Return success response with data
            return ResponseEntity.ok(new ApiResponse("success", "Seller Types retrieved successfully.", entities));
        } catch (Exception e) {
            // Handle unexpected exceptions
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }
    

}
