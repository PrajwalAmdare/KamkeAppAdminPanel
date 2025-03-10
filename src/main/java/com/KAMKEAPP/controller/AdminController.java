package com.KAMKEAPP.controller;

import java.awt.PageAttributes.MediaType;
import java.io.IOException;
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