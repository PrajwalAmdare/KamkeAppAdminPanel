package com.KAMKEAPP.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.ProductDTO;
import com.KAMKEAPP.model.SellerProduct;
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



	@DeleteMapping({ "/{id}" })
	@PreAuthorize("hasAuthority('ADMIN')")
	public ResponseEntity<Map<String, Object>> deleteSeller(@PathVariable Long id) {
		try {
			this.sellerService.deleteSeller(id);
			Map<String, Object> response = new HashMap<>();
			response.put("message", "Seller deleted successfully");
			response.put("status", "success");
			return ResponseEntity.ok(response);
		} catch (RuntimeException e) {
			Map<String, Object> response = new HashMap<>();
			response.put("message", e.getMessage());
			response.put("status", "error");
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
		}
	}

	
	

	@PostMapping("/saveSellerProductsBySellerUsername/{sellerUsername}")
	public ResponseEntity<ApiResponse> saveMultipleProducts(
	        @PathVariable String sellerUsername,
	        @RequestBody List<SellerProduct> products) {

	    try {
	        List<SellerProduct> saved = sellerService.saveSellerProducts(products, sellerUsername);
	        return ResponseEntity.ok(new ApiResponse("success", "Products saved", saved));
	    } catch (IllegalArgumentException ex) {
	        return ResponseEntity.badRequest()
	                .body(new ApiResponse("warning", "Validation failed", ex.getMessage()));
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
        if(products != null)
        return ResponseEntity.ok(new ApiResponse("success", "Sellers with products fetched successfully", products));
        return ResponseEntity.status(404).body(new ApiResponse("error", "Product not found", null));
		}catch(Exception e) {
			return ResponseEntity.status(500)
					.body(new ApiResponse("error", "Failed to fetch products", e.getMessage()));
		}
	}
	
	@GetMapping("/productsInfoWithAllSellerByBrand/{brand}")
    public ResponseEntity<ApiResponse> getProductsWithSellerByBrand(@PathVariable String brand) {
       try {
    	   List<ProductDTO> products = sellerService.getProductsWithSellerByBrand(brand);
            if(products != null)
        return ResponseEntity.ok(new ApiResponse("success","Products with sellers for brand '" + brand + "' fetched successfully",products));
             return ResponseEntity.status(404).body(new ApiResponse("error", "Product not found", null));
       } catch(Exception e) {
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
			return ResponseEntity.status(404).body(new ApiResponse("error", "Product not found", null));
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
			return ResponseEntity.status(404).body(new ApiResponse("error", "Product not found", null));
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
			return ResponseEntity.status(404).body(new ApiResponse("error", "Product not found", null));
		} catch (Exception e) {
			return ResponseEntity.status(500)
					.body(new ApiResponse("error", "Failed to delete product", e.getMessage()));
		}
	}
}
