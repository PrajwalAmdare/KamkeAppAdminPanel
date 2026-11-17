/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpServletResponse
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.ResponseEntity
 *  org.springframework.security.access.prepost.PreAuthorize
 *  org.springframework.web.bind.annotation.DeleteMapping
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 *  org.springframework.web.multipart.MultipartFile
 */
package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.ManufacturerSellerStatsDTO;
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

@RestController
@RequestMapping(value = { "/api/manufacturer" })
@PreAuthorize(value = "hasAnyAuthority('MANUFACTURER', 'ROLE_MANUFACTURER')")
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
    @Value(value = "${upload.directory}")
    private String uploadDirectory;
    @Autowired
    private ProductInfoTemplateRepository productInfoTemplateRepository;
    @Autowired
    FileStorageService fileStorageService;

    @PostMapping(value = { "/saveBrand/{username}" })
    public ResponseEntity<ApiResponse> saveBrand(@PathVariable String username, @RequestParam String brandName,
            @RequestParam MultipartFile brandLogo, @RequestParam String brandDescription) {
        try {
            String uniqueFilename = this.fileStorageService.generateUniqueFilename(brandLogo.getOriginalFilename(),
                    "brand");
            String storedFilename = this.fileStorageService.storeFile(brandLogo, uniqueFilename);
            Brand brand = new Brand(username, brandName, storedFilename, brandDescription, "Seller");
            this.manufacturerService.saveBrand(brand);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse("success", "Brand saved successfully", brand));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse("error", "Failed to save brand", e.getMessage()));
        }
    }

    @GetMapping(value = { "/getAllBrands" })
    @PreAuthorize("permitAll()")
    public ResponseEntity<ApiResponse> getAllBrands() {
        List<Brand> brands = this.manufacturerService.getAllBrands();
        if (brands.isEmpty()) {
            return new ResponseEntity(new ApiResponse("success", "No brands found", null), HttpStatus.OK);
        }
        return new ResponseEntity(new ApiResponse("success", "Brands fetched successfully", brands), HttpStatus.OK);
    }

    @GetMapping(value = { "/getBrandsByUsername/{username}" })
    public ResponseEntity<ApiResponse> getBrandsByUsername(@PathVariable String username, HttpServletRequest req) {
        try {
            List<Brand> brands = this.manufacturerService.getBrandsByUsername(username);
            if (brands.isEmpty()) {
                return new ResponseEntity(new ApiResponse("success", "No brands found for username: " + username, null),
                        HttpStatus.OK);
            }
            return new ResponseEntity(new ApiResponse("success", "Brands fetched successfully", brands), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(new ApiResponse("error", "Error while fetching brands", e.getMessage()),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping(value = { "/deleteBrand/{brandId}" })
    public ResponseEntity<ApiResponse> deleteBrand(@PathVariable Long brandId) {
        try {
            Optional<Brand> optionalBrand = this.manufacturerService.getBrandById(brandId);
            if (!optionalBrand.isPresent()) {
                return new ResponseEntity(new ApiResponse("success", "Brand not found", null), HttpStatus.OK);
            }
            Brand brand = optionalBrand.get();
            this.fileStorageService.deleteFile(brand.getBrandLogo());
            this.manufacturerService.deleteBrandById(brandId);
            return new ResponseEntity(new ApiResponse("success", "Brand deleted successfully", null), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(new ApiResponse("error", "Error deleting brand", e.getMessage()),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(value = { "/uploadProductInfoTemplate" })
    public ResponseEntity<ApiResponse> uploadFile(@RequestParam(value = "file") MultipartFile file,
            @RequestParam(value = "username") String username) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", "File is missing or empty", null));
        }
        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.endsWith(".xlsx") && !originalName.endsWith(".xls")) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse("error", "Only .xlsx or .xls files are accepted", null));
        }
        try {
            Optional<Manufacturer> manuOpt = this.manufacturerRepository.findByUsername(username);
            if (!manuOpt.isPresent()) {
                return ResponseEntity.status(HttpStatus.OK).body(
                        new ApiResponse("success", "Manufacturer with username '" + username + "' not found", null));
            }
            this.userService.saveProductsFromExcel(file, username);
            String msg = "File uploaded and data saved successfully for brand owner: " + username;
            return ResponseEntity.ok(new ApiResponse("success", msg, null));
        } catch (IOException io) {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ApiResponse("error", "File could not be read: " + io.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Unexpected error while processing file", e.getMessage()));
        }
    }

    @GetMapping(value = { "/downloadProductInfoTemplateByUsername/{username}" })
    public void downloadFile(@PathVariable String username, HttpServletResponse response) throws Exception {
        this.userService.generateExcelForBrandOwner(username, response);
    }

    @GetMapping(value = { "/getProductsByBrandAndUsername/{brandName}/{username}" })
    public ResponseEntity<ApiResponse> getProductsByBrandAndUsername(@PathVariable String brandName,
            @PathVariable String username) {
        try {
            List<ProductInfoTemplate> products = this.productInfoTemplateRepository
                    .findByBrandNameAndUsername(brandName, username);
            if (products.isEmpty()) {
                return new ResponseEntity(
                        new ApiResponse("success",
                                "No products found for brand: " + brandName + " and username: " + username, null),
                        HttpStatus.OK);
            }
            return new ResponseEntity(new ApiResponse("success", "Products fetched successfully", products),
                    HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(new ApiResponse("error", "Error while fetching products", e.getMessage()),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(value = { "/getProductsByBrandName/{brandName}" })
    public ResponseEntity<ApiResponse> getProductsByBrandName(@PathVariable String brandName) {
        try {
            List<ProductInfoTemplate> products = this.productInfoTemplateRepository.findByBrandName(brandName);
            if (products.isEmpty()) {
                return new ResponseEntity(new ApiResponse("success", "No products found for brand: " + brandName, null),
                        HttpStatus.OK);
            }
            return new ResponseEntity(new ApiResponse("success", "Products fetched successfully", products),
                    HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(new ApiResponse("error", "Error while fetching products", e.getMessage()),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(value = { "/getProductsByUsername/{username}" })
    public ResponseEntity<ApiResponse> getProductsByUsername(@PathVariable String username) {
        try {
            List products = Optional.ofNullable(this.productInfoTemplateRepository.findByUsername(username))
                    .orElse(Collections.emptyList());
            if (products.isEmpty()) {
                return new ResponseEntity(new ApiResponse("success", "No products found for user: " + username, null),
                        HttpStatus.OK);
            }
            return new ResponseEntity(new ApiResponse("success", "Products fetched successfully", products),
                    HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(new ApiResponse("error", "Error while fetching products", e.getMessage()),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping(value = { "/deleteProduct/{productId}" })
    public ResponseEntity<ApiResponse> deleteProduct(@PathVariable Long productId) {
        try {
            boolean deleted = this.manufacturerService.deleteProductById(productId);
            if (deleted) {
                return new ResponseEntity(new ApiResponse("success", "Product deleted successfully", null),
                        HttpStatus.OK);
            }
            return new ResponseEntity(new ApiResponse("success", "Product not found", null), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(new ApiResponse("error", "Error deleting product", e.getMessage()),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(value = { "/manufacturer-stats/{manufacturerUsername}" })
    public ResponseEntity<ManufacturerSellerStatsDTO> getManufacturerSellerStats(
            @PathVariable String manufacturerUsername) {
        ManufacturerSellerStatsDTO dto = this.manufacturerService.getManufacturerSellerStats(manufacturerUsername);
        return ResponseEntity.ok(dto);
    }
}
