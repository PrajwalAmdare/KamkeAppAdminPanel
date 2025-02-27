package com.KAMKEAPP.controller;

import java.util.Map;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.AuthRequest;
import com.KAMKEAPP.DTOs.AuthResponse;
import com.KAMKEAPP.DTOs.RegistrationRequest;
import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.CustomerRepository;
import com.KAMKEAPP.repo.ManufacturerRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.securityConfig.JwtUtil;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import com.KAMKEAPP.service.UserService;


@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserService userDetailsService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CustomerService customerService;
    
    @Autowired
    private ManufacturerService manufacturerService;
    
    @Autowired
    private SellerService sellerService;
    
    @Autowired
    private ServiceProviderService serviceProviderService;
    
    
    @PostMapping("/register")
    @Transactional
    public ResponseEntity<ApiResponse> registerUser(@RequestBody RegistrationRequest request) {
        try {
            if (userRepository.findByUsername(request.getUsername()).isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(new ApiResponse("error", "User already exists!", null));
            }

            // 1️⃣ Save User Data
            User user = new User();
            user.setUsername(request.getUsername());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setMobileNo(request.getMobileNo());
            user.setRole(request.getRole());
            userRepository.save(user);

            // 2️⃣ Save Role-Specific Data
            switch (request.getRole()) {
                case CUSTOMER:
                    Customer customer = new Customer();
                    customer.setUsername(request.getUsername());
                    customer.setMobileNo(request.getMobileNo());
                    customer.setAddress(request.getAddress());
                    customer.setCustomerType(request.getCustomerType());
                   
                    customerService.save(customer);
                    break;

                case SERVICE_PROVIDER:
                    ServiceProvider serviceProvider = new ServiceProvider();
                    serviceProvider.setMobileNo(request.getMobileNo());
                    serviceProvider.setCompanyName(request.getCompanyName());
                    serviceProvider.setServiceType(request.getServiceType());
                    serviceProvider.setUsername(request.getUsername());
                    serviceProviderService.save(serviceProvider);
                    break;

                case SELLER:
                    Seller seller = new Seller();
                    seller.setShopName(request.getShopName());
                    seller.setGstNumber(request.getGstNumber());
                    seller.setUsername(request.getUsername());
                    seller.setMobileNo(request.getMobileNo());
                    sellerService.save(seller);
                    break;

                case MANUFACTURER:
                    Manufacturer manufacturer = new Manufacturer();
                    manufacturer.setBrandName(request.getBrandName());
                    manufacturer.setBrandWebsite(request.getBrandWebsite());
                    manufacturer.setUsername(request.getUsername());
                    manufacturer.setMobileNo(request.getMobileNo());
                    manufacturerService.save(manufacturer);
                    break;

                default:
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(new ApiResponse("error", "Invalid role!", null));
            }

            // 3️⃣ Generate JWT Token
            String token = jwtUtil.generateToken(user.getUsername());
            AuthResponse authResponse = new AuthResponse(user.getUsername(), token);

            return ResponseEntity.ok(new ApiResponse("success", "User registered successfully!", authResponse));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }



    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody AuthRequest authRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword()));

            UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getUsername());
            String token = jwtUtil.generateToken(userDetails);

            // Creating response with token and username
            AuthResponse authResponse = new AuthResponse(authRequest.getUsername(), token);

            return ResponseEntity.ok(new ApiResponse("success", "Login successful!", authResponse));

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse("error", "Invalid username or password", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }
    
    

}

