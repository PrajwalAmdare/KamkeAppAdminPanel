/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.ResponseEntity
 *  org.springframework.security.access.prepost.PreAuthorize
 *  org.springframework.web.bind.annotation.DeleteMapping
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.PutMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.ProductDTO;
import com.KAMKEAPP.DTOs.ProductViewResponseDTO;
import com.KAMKEAPP.DTOs.SellerFullAnalyticsDTO;
import com.KAMKEAPP.model.RatingAndFeedback;
import com.KAMKEAPP.model.SellerProduct;
import com.KAMKEAPP.repo.ExpertiseRepository;
import com.KAMKEAPP.repo.RatingAndFeedbackRepository;
import com.KAMKEAPP.repo.SellerProductRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.FileStorageService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import java.util.ArrayList;
import java.util.List;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = { "/api/seller" })
@PreAuthorize(value = "hasAnyAuthority('SELLER', 'ROLE_SELLER')")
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
    @Autowired
    private RatingAndFeedbackRepository ratingAndFeedbackRepository;

    SellerController(ExpertiseRepository expertiseRepository) {
        this.expertiseRepository = expertiseRepository;
    }

    @GetMapping(value = { "/myRatings/{id}", "/getReviewsBySeller/{id}" })
    @PreAuthorize("hasAnyAuthority('CUSTOMER', 'ROLE_CUSTOMER', 'SERVICE_PROVIDER', 'ROLE_SERVICE_PROVIDER', "
            + "'SELLER', 'ROLE_SELLER', 'MANUFACTURER', 'ROLE_MANUFACTURER', 'ADMIN', 'ROLE_ADMIN')")
    public ResponseEntity<ApiResponse> getMyRatings(@PathVariable Long id) {
        try {
            List<RatingAndFeedback> ratings = this.ratingAndFeedbackRepository.findBySellerId(id);
            return ResponseEntity.ok(new ApiResponse("success", "Ratings fetched successfully", ratings));
        } catch (Exception e) {
            return ResponseEntity.status((int) 500)
                    .body(new ApiResponse("error", "Error fetching ratings: " + e.getMessage(), null));
        }
    }

    @PostMapping(value = { "/saveSellerProductsBySellerUsername/{sellerUsername}" })
    public ResponseEntity<ApiResponse> saveMultipleProducts(@PathVariable String sellerUsername,
            @RequestBody List<SellerProduct> products) {
        try {
            List<SellerProduct> saved = this.sellerService.saveSellerProducts(products, sellerUsername);
            return ResponseEntity.ok(new ApiResponse("success", "Products saved", saved));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(new ApiResponse("warning", "Validation failed", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Server error", ex.getMessage()));
        }
    }

    @GetMapping(value = { "/getAllSellerProducts" })
    public ResponseEntity<ApiResponse> getAllSellerProducts() {
        try {
            return ResponseEntity.ok(new ApiResponse("success", "Products fetched successfully",
                    this.sellerService.getAllSellerProducts()));
        } catch (Exception e) {
            return ResponseEntity.status((int) 500)
                    .body(new ApiResponse("error", "Failed to fetch products", e.getMessage()));
        }
    }

    @GetMapping(value = { "/getSellerProductCategories" })
    @PreAuthorize("permitAll()")
    public ResponseEntity<ApiResponse> getSellerProductCategories() {
        try {
            return ResponseEntity.ok(new ApiResponse("success", "Product categories fetched successfully",
                    this.sellerService.getSellerProductCategories()));
        } catch (Exception e) {
            return ResponseEntity.status((int) 500)
                    .body(new ApiResponse("error", "Failed to fetch product categories", e.getMessage()));
        }
    }

    @GetMapping(value = { "/getProductsBySellerId/{sellerId}" })
    public ResponseEntity<ApiResponse> getProductsBySellerId(@PathVariable Long sellerId) {
        try {
            List<SellerProduct> products = this.sellerProductRepository.findBySellerId(sellerId);
            return ResponseEntity.ok(new ApiResponse("success", "Products fetched successfully", products));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Failed to fetch products: " + e.getMessage(), null));
        }
    }

    @GetMapping(value = { "/productsInfoWithAllSeller" })
    public ResponseEntity<ApiResponse> getAllSellersWithProducts() {
        try {
            List<ProductDTO> products = this.sellerService.getAllSellersWithProducts();
            if (products != null) {
                return ResponseEntity
                        .ok(new ApiResponse("success", "Sellers with products fetched successfully", products));
            }
            return ResponseEntity.status((int) 200).body(new ApiResponse("error", "Product not found", null));
        } catch (Exception e) {
            return ResponseEntity.status((int) 500)
                    .body(new ApiResponse("error", "Failed to fetch products", e.getMessage()));
        }
    }

    @GetMapping(value = { "/productsInfoWithAllSellerByBrand/{brand}" })
    public ResponseEntity<ApiResponse> getProductsWithSellerByBrand(@PathVariable String brand,
            @RequestParam double latitude, @RequestParam double longitude,
            @RequestParam(required = false) String sortOption) {
        try {
            List<ProductDTO> products = this.sellerService.getProductsWithSellerByBrand(brand, latitude, longitude,
                    sortOption);
            if (products != null && !products.isEmpty()) {
                return ResponseEntity.ok(new ApiResponse("success",
                        "Products with sellers for brand '" + brand + "' fetched successfully", products));
            }
            return ResponseEntity.status((int) 200).body(new ApiResponse("error", "Product not found", null));
        } catch (Exception e) {
            return ResponseEntity.status((int) 500)
                    .body(new ApiResponse("error", "Failed to fetch products", e.getMessage()));
        }
    }

    @GetMapping(value = { "/productsInfoWithAllSellerByCategory/{category}" })
    public ResponseEntity<ApiResponse> getProductsWithSellerByCategory(@PathVariable String category,
            @RequestParam double latitude, @RequestParam double longitude,
            @RequestParam(required = false) String sortOption) {
        try {
            List<ProductDTO> products = this.sellerService.getProductsWithSellerByCategory(category, latitude,
                    longitude, sortOption);
            if (products != null && !products.isEmpty()) {
                return ResponseEntity.ok(new ApiResponse("success",
                        "Products with sellers for category '" + category + "' fetched successfully", products));
            }
            return ResponseEntity.status((int) 200).body(new ApiResponse("error", "Product not found", null));
        } catch (Exception e) {
            return ResponseEntity.status((int) 500)
                    .body(new ApiResponse("error", "Failed to fetch products", e.getMessage()));
        }
    }

    @GetMapping(value = { "/getSellerProductById/{id}" })
    public ResponseEntity<ApiResponse> getSellerProductById(@PathVariable Long id) {
        try {
            SellerProduct product = this.sellerService.getSellerProductById(id);
            if (product != null) {
                return ResponseEntity.ok(new ApiResponse("success", "Product found", product));
            }
            return ResponseEntity.status((int) 200).body(new ApiResponse("error", "Product not found", null));
        } catch (Exception e) {
            return ResponseEntity.status((int) 500)
                    .body(new ApiResponse("error", "Failed to fetch product", e.getMessage()));
        }
    }

    @PutMapping(value = { "/updateSellerProduct/{id}" })
    public ResponseEntity<ApiResponse> updateSellerProduct(@PathVariable Long id,
            @RequestBody SellerProduct updatedProduct) {
        try {
            SellerProduct product = this.sellerService.updateSellerProduct(id, updatedProduct);
            if (product != null) {
                return ResponseEntity.ok(new ApiResponse("success", "Product updated successfully", product));
            }
            return ResponseEntity.status((int) 200).body(new ApiResponse("error", "Product not found", null));
        } catch (Exception e) {
            return ResponseEntity.status((int) 500)
                    .body(new ApiResponse("error", "Failed to update product", e.getMessage()));
        }
    }

    @DeleteMapping(value = { "/deleteSellerProduct/{id}" })
    public ResponseEntity<ApiResponse> deleteSellerProduct(@PathVariable Long id) {
        try {
            boolean deleted = this.sellerService.deleteSellerProduct(id);
            if (deleted) {
                return ResponseEntity.ok(new ApiResponse("success", "Product deleted successfully", null));
            }
            return ResponseEntity.status((int) 200).body(new ApiResponse("error", "Product not found", null));
        } catch (Exception e) {
            return ResponseEntity.status((int) 500)
                    .body(new ApiResponse("error", "Failed to delete product", e.getMessage()));
        }
    }

    @PostMapping(value = { "/{sellerId}/view" })
    public ResponseEntity<?> recordView(@PathVariable Long sellerId, @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false, defaultValue = "1") int limit) {
        try {
            if (productId != null) {
                this.sellerService.recordProductView(sellerId, productId, customerId);
                List<SellerProduct> topProducts = this.sellerService.getTopViewedProducts(sellerId, limit);
                ProductViewResponseDTO response = new ProductViewResponseDTO("Product view recorded", topProducts);
                return ResponseEntity.ok(response);
            }
            this.sellerService.recordSellerProfileView(sellerId, customerId);
            return ResponseEntity.ok(new ApiResponse("success", "Seller profile view recorded", null));
        } catch (Exception e) {
            if (productId != null) {
                ProductViewResponseDTO response = new ProductViewResponseDTO(
                        "Error recording product view: " + e.getMessage(), new ArrayList<SellerProduct>());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Error recording view", e.getMessage()));
        }
    }

    @PostMapping(value = { "/{sellerId}/searchAppearance" })
    public ResponseEntity<ApiResponse> recordSearchAppearance(@PathVariable Long sellerId,
            @RequestParam(required = false) Long customerId) {
        try {
            this.sellerService.recordSellerSearchAppearance(sellerId, customerId);
            return ResponseEntity.ok(new ApiResponse("success", "Seller search appearance recorded", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Error recording search appearance", e.getMessage()));
        }
    }

    @GetMapping(value = { "/getSellerFullAnalytics/{sellerId}" })
    public ResponseEntity<SellerFullAnalyticsDTO> getSellerFullAnalytics(@PathVariable Long sellerId,
            @RequestParam(name = "limit", defaultValue = "1") int limit) {
        SellerFullAnalyticsDTO dto = this.sellerService.getSellerFullAnalytics(sellerId, limit);
        return ResponseEntity.ok(dto);
    }
}
