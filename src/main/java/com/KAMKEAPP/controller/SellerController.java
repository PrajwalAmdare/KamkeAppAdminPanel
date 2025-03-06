package com.KAMKEAPP.controller;

import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/seller")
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

    @PostMapping
    public ResponseEntity<Map<String, Object>> registerSeller(@RequestBody Seller seller) {
        try {
            Seller savedSeller = sellerService.registerSeller(seller);
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", "Seller registered successfully");
            response.put("status", "success");
            response.put("data", savedSeller);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getSellerById(@PathVariable Long id) {
        Optional<Seller> seller = sellerService.getSellerById(id);
        if (seller.isPresent()) {
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", "Seller found");
            response.put("status", "success");
            response.put("data", seller.get());
            return ResponseEntity.ok(response);
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Seller not found");
            response.put("status", "error");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @GetMapping("/all")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAllSellers() {
        List<Seller> sellers = sellerService.getAllSellers();
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Sellers retrieved successfully");
        response.put("status", "success");
        response.put("data", sellers);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateSeller(@PathVariable Long id, @RequestBody Seller sellerDetails) {
        try {
            Seller updatedSeller = sellerService.updateSeller(id, sellerDetails);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Seller updated successfully");
            response.put("status", "success");
            response.put("data", updatedSeller);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Map<String, Object>> deleteSeller(@PathVariable Long id) {
        try {
            sellerService.deleteSeller(id);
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

    @GetMapping("/dashboard")
    public String dashboard() {
        return "Welcome Seller!";
    }
}
