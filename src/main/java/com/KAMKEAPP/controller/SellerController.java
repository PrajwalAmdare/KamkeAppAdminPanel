package com.KAMKEAPP.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.ProductDTO;
import com.KAMKEAPP.DTOs.ProductViewResponseDTO;
import com.KAMKEAPP.DTOs.SellerFullAnalyticsDTO;
import com.KAMKEAPP.model.SellerProduct;
import com.KAMKEAPP.repo.ExpertiseRepository;
import com.KAMKEAPP.repo.SellerProductRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.FileStorageService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;

@RestController
@RequestMapping({ "/api/seller" })
@PreAuthorize("hasAuthority('SELLER')")
public class SellerController {

	private final ExpertiseRepository expertiseRepository;
	@Autowired
	private SellerService sellerService;

	@Autowired
	private CustomerService customerService;

	@Autowired
	private ManufacturerService manufacturerService;

	@Autowired
	private ServiceProviderService serviceProviderService;

	@Autowired
	private SellerRepository sellerRepository;

	@Autowired
	private SellerProductRepository sellerProductRepository;

	@Autowired
	private FileStorageService fileStorageService;

	SellerController(ExpertiseRepository expertiseRepository) {
		this.expertiseRepository = expertiseRepository;
	}


	@PostMapping("/saveSellerProductsBySellerUsername/{sellerUsername}")
	public ResponseEntity<ApiResponse> saveMultipleProducts(@PathVariable String sellerUsername,
			@RequestBody List<SellerProduct> products) {

		try {
			List<SellerProduct> saved = sellerService.saveSellerProducts(products, sellerUsername);
			return ResponseEntity.ok(new ApiResponse("success", "Products saved", saved));
		} catch (IllegalArgumentException ex) {
			return ResponseEntity.badRequest().body(new ApiResponse("warning", "Validation failed", ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Server error", ex.getMessage()));
		}
	}

	@GetMapping({ "/getAllSellerProducts" })
	public ResponseEntity<ApiResponse> getAllSellerProducts() {
		try {
			return ResponseEntity.ok(new ApiResponse("success", "Products fetched successfully",
					this.sellerService.getAllSellerProducts()));
		} catch (Exception e) {
			return ResponseEntity.status(500)
					.body(new ApiResponse("error", "Failed to fetch products", e.getMessage()));
		}
	}

	@GetMapping("/getSellerProductCategories")
	public ResponseEntity<ApiResponse> getSellerProductCategories() {
		try {
			return ResponseEntity.ok(new ApiResponse("success", "Product categories fetched successfully",
					sellerService.getSellerProductCategories()));
		} catch (Exception e) {
			return ResponseEntity.status(500)
					.body(new ApiResponse("error", "Failed to fetch product categories", e.getMessage()));
		}
	}

	

	@GetMapping("/getProductsBySellerId/{sellerId}")
	public ResponseEntity<ApiResponse> getProductsBySellerId(@PathVariable Long sellerId) {
		try {
			List<SellerProduct> products = sellerProductRepository.findBySellerId(sellerId);
			return ResponseEntity.ok(new ApiResponse("success", "Products fetched successfully", products));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Failed to fetch products: " + e.getMessage(), null));
		}
	}

	@GetMapping("/productsInfoWithAllSeller")
	public ResponseEntity<ApiResponse> getAllSellersWithProducts() {
		try {
			List<ProductDTO> products = sellerService.getAllSellersWithProducts();
			if (products != null)
				return ResponseEntity
						.ok(new ApiResponse("success", "Sellers with products fetched successfully", products));
			return ResponseEntity.status(200).body(new ApiResponse("error", "Product not found", null));
		} catch (Exception e) {
			return ResponseEntity.status(500)
					.body(new ApiResponse("error", "Failed to fetch products", e.getMessage()));
		}
	}

	@GetMapping("/productsInfoWithAllSellerByBrand/{brand}")
	public ResponseEntity<ApiResponse> getProductsWithSellerByBrand(@PathVariable String brand,
			@RequestParam double latitude, @RequestParam double longitude) {
		try {
			List<ProductDTO> products = sellerService.getProductsWithSellerByBrand(brand, latitude, longitude);

			if (products != null && !products.isEmpty()) {
				return ResponseEntity.ok(new ApiResponse("success",
						"Products with sellers for brand '" + brand + "' fetched successfully", products));
			}
			return ResponseEntity.status(200).body(new ApiResponse("error", "Product not found", null));
		} catch (Exception e) {
			return ResponseEntity.status(500)
					.body(new ApiResponse("error", "Failed to fetch products", e.getMessage()));
		}
	}
	
	@GetMapping("/productsInfoWithAllSellerByCategory/{category}")
	public ResponseEntity<ApiResponse> getProductsWithSellerByCategory(
	        @PathVariable String category,
	        @RequestParam double latitude,
	        @RequestParam double longitude) {
	    try {
	        List<ProductDTO> products = sellerService.getProductsWithSellerByCategory(category, latitude, longitude);

	        if (products != null && !products.isEmpty()) {
	            return ResponseEntity.ok(new ApiResponse(
	                "success",
	                "Products with sellers for category '" + category + "' fetched successfully",
	                products
	            ));
	        }
	        return ResponseEntity.status(200).body(new ApiResponse("error", "Product not found", null));
	    } catch (Exception e) {
	        return ResponseEntity.status(500)
	                             .body(new ApiResponse("error", "Failed to fetch products", e.getMessage()));
	    }
	}


	@GetMapping({ "/getSellerProductById/{id}" })
	public ResponseEntity<ApiResponse> getSellerProductById(@PathVariable Long id) {
		try {
			SellerProduct product = this.sellerService.getSellerProductById(id);
			if (product != null)
				return ResponseEntity.ok(new ApiResponse("success", "Product found", product));
			return ResponseEntity.status(200).body(new ApiResponse("error", "Product not found", null));
		} catch (Exception e) {
			return ResponseEntity.status(500).body(new ApiResponse("error", "Failed to fetch product", e.getMessage()));
		}
	}

	@PutMapping({ "/updateSellerProduct/{id}" })
	public ResponseEntity<ApiResponse> updateSellerProduct(@PathVariable Long id,
			@RequestBody SellerProduct updatedProduct) {
		try {
			SellerProduct product = this.sellerService.updateSellerProduct(id, updatedProduct);
			if (product != null)
				return ResponseEntity.ok(new ApiResponse("success", "Product updated successfully", product));
			return ResponseEntity.status(200).body(new ApiResponse("error", "Product not found", null));
		} catch (Exception e) {
			return ResponseEntity.status(500)
					.body(new ApiResponse("error", "Failed to update product", e.getMessage()));
		}
	}

	@DeleteMapping({ "/deleteSellerProduct/{id}" })
	public ResponseEntity<ApiResponse> deleteSellerProduct(@PathVariable Long id) {
		try {
			boolean deleted = this.sellerService.deleteSellerProduct(id);
			if (deleted)
				return ResponseEntity.ok(new ApiResponse("success", "Product deleted successfully", null));
			return ResponseEntity.status(200).body(new ApiResponse("error", "Product not found", null));
		} catch (Exception e) {
			return ResponseEntity.status(500)
					.body(new ApiResponse("error", "Failed to delete product", e.getMessage()));
		}
	}
	

    

    
    @PostMapping("/{sellerId}/view")
    public ResponseEntity<?> recordView(
            @PathVariable Long sellerId,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false, defaultValue = "1") int limit) {
        try {
            if (productId != null) {
                sellerService.recordProductView(sellerId, productId, customerId);
                List<SellerProduct> topProducts = sellerService.getTopViewedProducts(sellerId, limit);
                ProductViewResponseDTO response = new ProductViewResponseDTO("Product view recorded", topProducts);
                return ResponseEntity.ok(response);
            } else {
                sellerService.recordSellerProfileView(sellerId, customerId);
                return ResponseEntity.ok(new ApiResponse("success", "Seller profile view recorded", null));
            }
        } catch (Exception e) {
            if (productId != null) {
                ProductViewResponseDTO response = new ProductViewResponseDTO("Error recording product view: " + e.getMessage(), new ArrayList<>());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(new ApiResponse("error", "Error recording view", e.getMessage()));
            }
        }
    }

    @PostMapping("/{sellerId}/searchAppearance")
    public ResponseEntity<ApiResponse> recordSearchAppearance(@PathVariable Long sellerId,
                                                              @RequestParam(required = false) Long customerId) {
        try {
            sellerService.recordSellerSearchAppearance(sellerId, customerId);
            return ResponseEntity.ok(new ApiResponse("success", "Seller search appearance recorded", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Error recording search appearance", e.getMessage()));
        }
    }

	
    
	@GetMapping("/getSellerFullAnalytics/{sellerId}")
	public ResponseEntity<SellerFullAnalyticsDTO> getSellerFullAnalytics(
	        @PathVariable Long sellerId,
	        @RequestParam(name = "limit", defaultValue = "1") int limit) {
	    SellerFullAnalyticsDTO dto = sellerService.getSellerFullAnalytics(sellerId, limit);
	    return ResponseEntity.ok(dto);
	}

}
