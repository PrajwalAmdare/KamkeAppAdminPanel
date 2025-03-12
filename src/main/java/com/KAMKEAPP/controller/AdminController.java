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
import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.Seller;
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
    
    
    @GetMapping("/getAllMembershipPlans")
    public ApiResponse getAllPlans() {
        List<MembershipPlan> plans = userService.getAllPlans();
        return plans != null && !plans.isEmpty() 
            ? new ApiResponse("success", "Membership plans retrieved successfully.", plans)
            : new ApiResponse("failure", "No membership plans found.", null);
    }

    @PostMapping("/saveOrUpdate")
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
        
        return plan != null
            ? new ApiResponse("success", "Membership plan retrieved successfully.", plan)
            : new ApiResponse("failure", "Membership plan not found.", null);
    }


    @DeleteMapping("/deletePlanById/{id}")
    public ApiResponse deletePlan(@PathVariable Long id) {
        userService.deletePlan(id);
        return new ApiResponse("success", "Membership plan deleted successfully.", null);
    }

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

    @GetMapping("/getApprovedServiceProviders/pending")
    public ApiResponse getPendingServiceProviders() {
        List<ServiceProvider> pendingProviders = serviceProviderService.getServiceProvidersByFlag(false);
        return pendingProviders != null && !pendingProviders.isEmpty()
            ? new ApiResponse("success", "Pending service providers retrieved successfully.", pendingProviders)
            : new ApiResponse("failure", "No pending service providers found.", null);
    }
    
    @PostMapping("/uploadProductInfoTemplate")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file,
                                             @RequestParam("username") String username) {
        try {
        	userService.saveProductsFromExcel(file, username);
            return ResponseEntity.ok("File uploaded and data saved successfully for Brand Owner: " + username);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }
    
    @GetMapping("/downloadProductInfoTemplateByUsername/{username}")
    public void downloadFile(@PathVariable String username, HttpServletResponse response) throws Exception {
    	userService.generateExcelForBrandOwner(username, response);
    }
    // akansha code




        // Endpoint for saving the banner along with the image
//        @ResponseBody
//        @PostMapping("/saveOrUpdateFixedDepositeCollector")
//        public ResponseEntity<String> saveOrUpdateFixDepositeCollector(
//                @ModelAttribute Banner banner,  // Assuming 'Banner' is a form object
//                @RequestParam(value = "photoWithAadhar", required = false) MultipartFile photoWithAadhar) {
//            
//            // Log the received file (for debugging purposes)
//            if (photoWithAadhar != null) {
//                System.out.println("Received file: " + photoWithAadhar.getOriginalFilename());
//            }
//
//            // Delegate the save process to the service
//            ApiResponse<Banner>  saveBanner= userService.save(banner, photoWithAadhar);
//
//            // Return the appropriate response based on service outcome
//            if (response != null && response.getData() != null) {
//                return ResponseEntity.ok("success");
//            } else {
//                return ResponseEntity.badRequest().body("fail");
//            }
//        }

   /* @ResponseBody
    @PostMapping("/saveBannerImg")
    public ResponseEntity<ApiResponse> saveBannerImage(@RequestParam(value = "image", required = false) MultipartFile image) {
        // Call the service to save the image and get the Banner object
        ApiResponse response = userService.saveBannerImage(image);

        // Return the response with status OK or INTERNAL_SERVER_ERROR
        return new ResponseEntity<>(response, response.getStatus().equals("success") ? HttpStatus.OK : HttpStatus.INTERNAL_SERVER_ERROR);
    }*/

  /*  @PostMapping("/saveBannerImg1")
    @ResponseBody
    public ApiResponse saveBannerImage(@RequestParam("bannerImages") MultipartFile image) {
        try {
            // Call service to save the banner image
            userService.saveBannerImage(image);
            return new ApiResponse("Banner image saved successfully", "", true);
        } catch (Exception e) {
            e.printStackTrace();
            return new ApiResponse("Failed to save banner image", "", false);
        }
    }
    */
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

	    // Map each BannerImages entity to a response object containing id and images as a single string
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
    
    	
	//institude code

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

    
    
// service category 
    
	/*
	 * // Fetch all categories
	 * 
	 * @GetMapping("/getAllCategories") public ResponseEntity<ApiResponse>
	 * getAllCategories() { List<ServiceCategory> categories =
	 * serviceCategoryService.getAllCategories();
	 * 
	 * List<Map<String, Object>> data = categories.stream().map(category -> Map.of(
	 * "id", category.getId(), "categoryName", category.getCategoryName(),
	 * "categoryImage", category.getCategoryImage() )).collect(Collectors.toList());
	 * 
	 * return ResponseEntity.ok(new ApiResponse("success", "Categories retrieved",
	 * data)); }
	 * 
	 * // Save or Update Category
	 * 
	 * @PostMapping(value = "/saveOrUpdate", consumes =
	 * {MediaType.MULTIPART_FORM_DATA_VALUE}) public ResponseEntity<ApiResponse>
	 * saveOrUpdateCategory(
	 * 
	 * @RequestParam(value = "id", required = false) Long id,
	 * 
	 * @RequestParam("categoryName") String categoryName,
	 * 
	 * @RequestParam(value = "imageFile", required = false) MultipartFile imageFile)
	 * throws IOException {
	 * 
	 * if (id == null) { serviceCategoryService.saveCategory(categoryName,
	 * imageFile); return ResponseEntity.ok(new ApiResponse("success",
	 * "Category saved successfully", null)); } else {
	 * serviceCategoryService.updateCategory(id, categoryName, imageFile); return
	 * ResponseEntity.ok(new ApiResponse("success", "Category updated successfully",
	 * null)); } }
	 * 
	 * // Delete a category
	 * 
	 * @DeleteMapping("/delete/{id}") public ResponseEntity<ApiResponse>
	 * deleteCategory(@PathVariable Long id) {
	 * serviceCategoryService.deleteCategory(id); return ResponseEntity.ok(new
	 * ApiResponse("success", "Category deleted successfully", null)); }
	 */
}