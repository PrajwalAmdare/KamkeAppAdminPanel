package com.KAMKEAPP.controller;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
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
import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.ProductInfoTemplate;
import com.KAMKEAPP.repo.ManufacturerRepository;
import com.KAMKEAPP.repo.ProductInfoTemplateRepository;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.FileStorageService;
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
	private ManufacturerRepository manufacturerRepository;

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
	
	@Autowired FileStorageService fileStorageService;

	// --- Brand ---

	@PostMapping("/saveBrand/{username}")
	public ResponseEntity<ApiResponse> saveBrand(@PathVariable String username,
	                                             @RequestParam String brandName,
	                                             @RequestParam MultipartFile brandLogo,
	                                             @RequestParam String brandDescription) {
	    try {
	        // Generate unique file name
	        String uniqueFilename = fileStorageService.generateUniqueFilename(brandLogo.getOriginalFilename(), "brand");

	        // Store file
	        String storedFilename = fileStorageService.storeFile(brandLogo, uniqueFilename);

	        // Save brand with image filename
	        Brand brand = new Brand(username, brandName, storedFilename, brandDescription, "Seller");

	        manufacturerService.saveBrand(brand);

	        return ResponseEntity.status(HttpStatus.CREATED)
	                .body(new ApiResponse("success", "Brand saved successfully", brand));

	    } catch (Exception e) {
	        return ResponseEntity.internalServerError()
	                .body(new ApiResponse("error", "Failed to save brand", e.getMessage()));
	    }
	}

	@GetMapping("/getAllBrands")
	public ResponseEntity<ApiResponse> getAllBrands() {
	    List<Brand> brands = manufacturerService.getAllBrands();

	    if (brands.isEmpty()) {
	        return new ResponseEntity<>(new ApiResponse("error", "No brands found", null), HttpStatus.NOT_FOUND);
	    }

	    // Attach full image URL
	    for (Brand brand : brands) {
	        String fullImagePath = FileStorageService.ImagePath(brand.getBrandLogo());
	        brand.setBrandLogo(fullImagePath);  // optional: use DTO if you want to preserve original file name
	    }

	    return new ResponseEntity<>(new ApiResponse("success", "Brands fetched successfully", brands), HttpStatus.OK);
	}


	@GetMapping("/getBrandsByUsername/{username}")
	public ResponseEntity<ApiResponse> getBrandsByUsername(@PathVariable String username , HttpServletRequest req) {
	    try {
	        List<Brand> brands = manufacturerService.getBrandsByUsername(username);
	        if (brands.isEmpty()) {
	            return new ResponseEntity<>(new ApiResponse("error", "No brands found for username: " + username, null),
	                    HttpStatus.NOT_FOUND);
	        }

			/*
			 * // Add full logo URL for (Brand brand : brands) { String fullImagePath =
			 * UrlUtils.getBaseImagePath(req);
			 * brand.setBrandLogo(fullImagePath+"/"+brand.getBrandLogo()); }
			 */

	        return new ResponseEntity<>(new ApiResponse("success", "Brands fetched successfully", brands),
	                HttpStatus.OK);
	    } catch (Exception e) {
	        return new ResponseEntity<>(new ApiResponse("error", "Error while fetching brands", e.getMessage()),
	                HttpStatus.INTERNAL_SERVER_ERROR);
	    }
	}


	@DeleteMapping("/deleteBrand/{brandId}")
	public ResponseEntity<ApiResponse> deleteBrand(@PathVariable Long brandId) {
	    try {
	        Optional<Brand> optionalBrand = manufacturerService.getBrandById(brandId);
	        if (!optionalBrand.isPresent()) {
	            return new ResponseEntity<>(new ApiResponse("error", "Brand not found", null), HttpStatus.NOT_FOUND);
	        }

	        Brand brand = optionalBrand.get();

	        // Delete logo file from disk
	        fileStorageService.deleteFile(brand.getBrandLogo());

	        // Delete brand record
	        manufacturerService.deleteBrandById(brandId);

	        return new ResponseEntity<>(new ApiResponse("success", "Brand deleted successfully", null), HttpStatus.OK);

	    } catch (Exception e) {
	        return new ResponseEntity<>(new ApiResponse("error", "Error deleting brand", e.getMessage()),
	                HttpStatus.INTERNAL_SERVER_ERROR);
	    }
	}



	// Product

	@PostMapping("/uploadProductInfoTemplate")
	public ResponseEntity<ApiResponse> uploadFile(@RequestParam("file") MultipartFile file,
	                                              @RequestParam("username") String username) {

	    // Basic file validation
	    if (file == null || file.isEmpty()) {
	        return ResponseEntity.badRequest().body(new ApiResponse("error", "File is missing or empty", null));
	    }
	    String originalName = file.getOriginalFilename();
	    if (originalName == null || !(originalName.endsWith(".xlsx") || originalName.endsWith(".xls"))) {
	        return ResponseEntity.badRequest()
	                .body(new ApiResponse("error", "Only .xlsx or .xls files are accepted", null));
	    }

	    try {
	        // Ensure manufacturer exists (Java 8 style)
	        Optional<Manufacturer> manuOpt = manufacturerRepository.findByUsername(username);
	        if (!manuOpt.isPresent()) {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
	                    new ApiResponse("error", "Manufacturer with username '" + username + "' not found", null));
	        }

	        // Import products
	        userService.saveProductsFromExcel(file, username);

	        // Success response
	        String msg = "File uploaded and data saved successfully for brand owner: " + username;
	        return ResponseEntity.ok(new ApiResponse("success", msg, null));

	    } catch (IOException io) {
	        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
	                .body(new ApiResponse("error", "File could not be read: " + io.getMessage(), null));

	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(new ApiResponse("error", "Unexpected error while processing file", e.getMessage()));
	    }
	}


	@GetMapping("/downloadProductInfoTemplateByUsername/{username}")
	public void downloadFile(@PathVariable String username, HttpServletResponse response) throws Exception {
		userService.generateExcelForBrandOwner(username, response);
	}

	@GetMapping("/getProductsByBrandAndUsername/{brandName}/{username}")
	public ResponseEntity<ApiResponse> getProductsByBrandAndUsername(@PathVariable String brandName,
			@PathVariable String username) {
		try {
			List<ProductInfoTemplate> products = productInfoTemplateRepository.findByBrandNameAndUsername(brandName,
					username);

			if (products.isEmpty()) {
				return new ResponseEntity<>(
						new ApiResponse("error",
								"No products found for brand: " + brandName + " and username: " + username, null),
						HttpStatus.NOT_FOUND);
			}

			return new ResponseEntity<>(new ApiResponse("success", "Products fetched successfully", products),
					HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(new ApiResponse("error", "Error while fetching products", e.getMessage()),
					HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping("/getProductsByBrandName/{brandName}")
	public ResponseEntity<ApiResponse> getProductsByBrandName(@PathVariable String brandName) {
		try {
			List<ProductInfoTemplate> products = productInfoTemplateRepository.findByBrandName(brandName);
			if (products.isEmpty()) {
				return new ResponseEntity<>(new ApiResponse("error", "No products found for brand: " + brandName, null),
						HttpStatus.NOT_FOUND);
			}
			return new ResponseEntity<>(new ApiResponse("success", "Products fetched successfully", products),
					HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(new ApiResponse("error", "Error while fetching products", e.getMessage()),
					HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping("/getProductsByUsername/{username}")
	public ResponseEntity<ApiResponse> getProductsByUsername(@PathVariable String username) {
		try {
			List<ProductInfoTemplate> products = Optional.ofNullable(
				    productInfoTemplateRepository.findByUsername(username)
				).orElse(Collections.emptyList());

			if (products.isEmpty()) {
				return new ResponseEntity<>(new ApiResponse("error", "No products found for user: " + username, null),
						HttpStatus.NOT_FOUND);
			}
			return new ResponseEntity<>(new ApiResponse("success", "Products fetched successfully", products),
					HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(new ApiResponse("error", "Error while fetching products", e.getMessage()),
					HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@DeleteMapping("/deleteProduct/{productId}")
	public ResponseEntity<ApiResponse> deleteProduct(@PathVariable Long productId) {
		try {
			boolean deleted = manufacturerService.deleteProductById(productId);
			if (deleted) {
				return new ResponseEntity<>(new ApiResponse("success", "Product deleted successfully", null),
						HttpStatus.OK);
			} else {
				return new ResponseEntity<>(new ApiResponse("error", "Product not found", null), HttpStatus.NOT_FOUND);
			}
		} catch (Exception e) {
			return new ResponseEntity<>(new ApiResponse("error", "Error deleting product", e.getMessage()),
					HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

}
