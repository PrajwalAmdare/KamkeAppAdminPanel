package com.KAMKEAPP.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.model.Brand;
import com.KAMKEAPP.model.ProductInfoTemplate;
import com.KAMKEAPP.repo.ProductInfoTemplateRepository;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import com.KAMKEAPP.service.UserService;

@RestController
@RequestMapping("/api/manufacturer")
@PreAuthorize("hasAuthority('MANUFACTURER')")
public class ManufacturerController {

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
	
	@Value("${upload.directory}")
	private String uploadDirectory;
	
	@Autowired
	private ProductInfoTemplateRepository productInfoTemplateRepository;
	
	

	//--- Brand ---
	
	@PostMapping("/saveBrand/{username}")
	public ResponseEntity<ApiResponse> saveBrand(
	        @PathVariable String username,
	        @RequestParam String brandName,
	        @RequestParam("brandLogo") MultipartFile brandLogo,
	        @RequestParam String brandDescription,
	        @RequestParam String typeOfBrand) {

	    try {
	        // Ensure upload directory exists
	        File directory = new File(uploadDirectory);
	        if (!directory.exists()) {
	            directory.mkdirs();
	        }

	        // Handle file name uniqueness
	        String originalFilename = brandLogo.getOriginalFilename();
	        Path filePath = Paths.get(uploadDirectory, originalFilename);
	        int counter = 1;
	        while (Files.exists(filePath)) {
	            originalFilename = addCounterToFilename(originalFilename, counter++);
	            filePath = Paths.get(uploadDirectory, originalFilename);
	        }
	        Files.copy(brandLogo.getInputStream(), filePath);

	        // Save brand with username
	        Brand brand = new Brand(
	        		username,	
	        		brandName,
	        		originalFilename,
	        		brandDescription,	        		
	        		typeOfBrand
	             // Make sure your Brand entity has a username field
	        );

	        manufacturerService.saveBrand(brand);

	        return ResponseEntity
	                .status(HttpStatus.CREATED)
	                .body(new ApiResponse("success", "Brand saved successfully", brand));

	    } catch (IOException e) {
	        return ResponseEntity.internalServerError()
	                .body(new ApiResponse("error", "File upload failed", e.getMessage()));
	    } catch (Exception e) {
	        return ResponseEntity.badRequest()
	                .body(new ApiResponse("error", "Error saving brand", e.getMessage()));
	    }
	}

	private String addCounterToFilename(String filename, int counter) {
	    int dotIndex = filename.lastIndexOf(".");
	    if (dotIndex > 0) {
	        String name = filename.substring(0, dotIndex);
	        String extension = filename.substring(dotIndex);
	        return name + "_" + counter + extension;
	    } else {
	        return filename + "_" + counter;
	    }
	}
	
	@GetMapping("/getAllBrands")
	public ResponseEntity<ApiResponse> getAllBrands() {
	    List<Brand> brands = manufacturerService.getAllBrands();
	    if (brands.isEmpty()) {
	        return new ResponseEntity<>(
	            new ApiResponse("error", "No brands found", null),
	            HttpStatus.NOT_FOUND
	        );
	    }
	    return new ResponseEntity<>(
	        new ApiResponse("success", "Brands fetched successfully", brands),
	        HttpStatus.OK
	    );
	}


	@GetMapping("/getBrandsByUsername/{username}")
	public ResponseEntity<ApiResponse> getBrandsByUsername(@PathVariable String username) {
	    try {
	        List<Brand> brands = manufacturerService.getBrandsByUsername(username);
	        if (brands.isEmpty()) {
	            return new ResponseEntity<>(
	                new ApiResponse("error", "No brands found for username: " + username, null),
	                HttpStatus.NOT_FOUND
	            );
	        }
	        return new ResponseEntity<>(
	            new ApiResponse("success", "Brands fetched successfully", brands),
	            HttpStatus.OK
	        );
	    } catch (Exception e) {
	        return new ResponseEntity<>(
	            new ApiResponse("error", "Error while fetching brands", e.getMessage()),
	            HttpStatus.INTERNAL_SERVER_ERROR
	        );
	    }
	}
	
	@DeleteMapping("/deleteBrand/{brandId}")
	public ResponseEntity<ApiResponse> deleteBrand(@PathVariable Long brandId) {
	    try {
	        boolean deleted = manufacturerService.deleteBrandById(brandId);
	        if (deleted) {
	            return new ResponseEntity<>(
	                new ApiResponse("success", "Brand deleted successfully", null),
	                HttpStatus.OK
	            );
	        } else {
	            return new ResponseEntity<>(
	                new ApiResponse("error", "Brand not found", null),
	                HttpStatus.NOT_FOUND
	            );
	        }
	    } catch (Exception e) {
	        return new ResponseEntity<>(
	            new ApiResponse("error", "Error deleting brand", e.getMessage()),
	            HttpStatus.INTERNAL_SERVER_ERROR
	        );
	    }
	}

	
	//Product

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
    
    @GetMapping("/getAllProductInfo")
    public ResponseEntity<ApiResponse> getAllProductInfoTemplates() {
        try {
            List<ProductInfoTemplate> products = productInfoTemplateRepository.findAll();

            if (products.isEmpty()) {
                return new ResponseEntity<>(
                    new ApiResponse("error", "No product templates found", null),
                    HttpStatus.NOT_FOUND
                );
            }

            return new ResponseEntity<>(
                new ApiResponse("success", "Product templates fetched successfully", products),
                HttpStatus.OK
            );

        } catch (Exception e) {
            return new ResponseEntity<>(
                new ApiResponse("error", "An error occurred while fetching product templates", e.getMessage()),
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }
    

	@GetMapping("/downloadProductInfoTemplateByUsername/{username}")
	public void downloadFile(@PathVariable String username, HttpServletResponse response) throws Exception {
		userService.generateExcelForBrandOwner(username, response);
	}

	@GetMapping("/getProductsByBrandAndUsername/{brandName}/{username}")
	public ResponseEntity<ApiResponse> getProductsByBrandAndUsername(
	        @PathVariable String brandName,
	        @PathVariable String username) {
	    try {
	        List<ProductInfoTemplate> products = productInfoTemplateRepository.findByBrandNameAndUsername(brandName, username);
	        
	        if (products.isEmpty()) {
	            return new ResponseEntity<>(
	                new ApiResponse("error", "No products found for brand: " + brandName + " and username: " + username, null),
	                HttpStatus.NOT_FOUND
	            );
	        }

	        return new ResponseEntity<>(
	            new ApiResponse("success", "Products fetched successfully", products),
	            HttpStatus.OK
	        );
	    } catch (Exception e) {
	        return new ResponseEntity<>(
	            new ApiResponse("error", "Error while fetching products", e.getMessage()),
	            HttpStatus.INTERNAL_SERVER_ERROR
	        );
	    }
	}


	
	@GetMapping("/getProductsByBrandName/{brandName}")
	public ResponseEntity<ApiResponse> getProductsByBrandName(@PathVariable String brandName) {
	    List<ProductInfoTemplate> products = productInfoTemplateRepository.findByBrandName(brandName);
	    if (products.isEmpty()) {
	        return new ResponseEntity<>(
	            new ApiResponse("error", "No products found for brand: " + brandName, null),
	            HttpStatus.NOT_FOUND
	        );
	    }
	    return new ResponseEntity<>(
	        new ApiResponse("success", "Products fetched successfully", products),
	        HttpStatus.OK
	    );
	}
	
	@GetMapping("/getProductsByUsername/{username}")
	public ResponseEntity<ApiResponse> getProductsByUsername(@PathVariable String username) {
	    List<ProductInfoTemplate> products = productInfoTemplateRepository.findByUsername(username);
	    if (products.isEmpty()) {
	        return new ResponseEntity<>(
	            new ApiResponse("error", "No products found for user: " + username, null),
	            HttpStatus.NOT_FOUND
	        );
	    }
	    return new ResponseEntity<>(
	        new ApiResponse("success", "Products fetched successfully", products),
	        HttpStatus.OK
	    );
	}
	
	@DeleteMapping("/deleteProduct/{productId}")
	public ResponseEntity<ApiResponse> deleteProduct(@PathVariable Long productId) {
	    try {
	        boolean deleted = manufacturerService.deleteProductById(productId);
	        if (deleted) {
	            return new ResponseEntity<>(
	                new ApiResponse("success", "Product deleted successfully", null),
	                HttpStatus.OK
	            );
	        } else {
	            return new ResponseEntity<>(
	                new ApiResponse("error", "Product not found", null),
	                HttpStatus.NOT_FOUND
	            );
	        }
	    } catch (Exception e) {
	        return new ResponseEntity<>(
	            new ApiResponse("error", "Error deleting product", e.getMessage()),
	            HttpStatus.INTERNAL_SERVER_ERROR
	        );
	    }
	}


}
