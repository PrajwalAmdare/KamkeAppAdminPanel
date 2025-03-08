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
import com.KAMKEAPP.DTOs.UserResponse;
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
    
    
    @PostMapping("/registerOrUpdate")
    public ResponseEntity<ApiResponse> registerOrUpdateUser(@RequestBody RegistrationRequest request) {
        try {
            Optional<User> existingUser = userDetailsService.findById(request.getId());

            // Check if user with the same username and role already exists
            if (userDetailsService.findByUsernameAndRole(request.getUsername(), request.getRole()).isPresent() && existingUser.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(new ApiResponse("error", "User with this role and username already exists!", null));
            }

            User user;
            boolean isNewUser = existingUser.isPresent();

            if (isNewUser) {
                user = new User();
                user.setId(request.getId());
                user.setPassword(passwordEncoder.encode(request.getPassword()));
            } else {
                user = existingUser.get();
                if (request.getPassword() != null && !request.getPassword().isEmpty()) {
                    user.setPassword(passwordEncoder.encode(request.getPassword()));
                }
            }

            user.setUsername(request.getUsername());
            user.setMobileNo(request.getMobileNo());
            user.setRole(request.getRole());
            userDetailsService.save(user);

            // Handle Role-Specific Data
            switch (request.getRole()) {
                case CUSTOMER:
                    Optional<Customer> existingCustomer = customerService.findByUsername(request.getUsername());
                    Customer customer = existingCustomer.orElse(new Customer());
                    
                    customer.setUsername(request.getUsername());
                    customer.setMobileNo(request.getMobileNo());
                    customer.setAddress(request.getAddress());
                    customer.setFlag(true);
                    customerService.save(customer);
                    break;

                case SERVICE_PROVIDER:
                    Optional<ServiceProvider> existingProvider = serviceProviderService.findByUsername(request.getUsername());
                    ServiceProvider serviceProvider = existingProvider.orElse(new ServiceProvider());
                    
                    serviceProvider.setMobileNo(request.getMobileNo());
                    serviceProvider.setCompanyName(request.getCompanyName());
                    serviceProvider.setServiceType(request.getServiceType());
                    serviceProvider.setUsername(request.getUsername());
                    serviceProvider.setAvailibility(request.getAvailibility());
                    serviceProvider.setFlag(false);
                    serviceProviderService.save(serviceProvider);
                    break;

                case SELLER:
                    Optional<Seller> existingSeller = sellerService.findByUsername(request.getUsername());
                    Seller seller = existingSeller.orElse(new Seller());
                  
                    seller.setShopName(request.getShopName());
                    seller.setGstNumber(request.getGstNumber());
                    seller.setUsername(request.getUsername());
                    seller.setMobileNo(request.getMobileNo());
                    seller.setEmailAddress(request.getEmailAddress());
                    seller.setProprietorName(request.getProprietorName());
                    seller.setShopOpenTime(request.getShopOpenTime());
                    seller.setSellerType(request.getSellerType());
                    seller.setSellerType(request.getAddress());
                    seller.setFlag(false); // Default to inactive until verification
                    sellerService.save(seller);
                    break;


                case MANUFACTURER:
                    Optional<Manufacturer> existingManufacturer = manufacturerService.findByUsername(request.getUsername());
                    Manufacturer manufacturer = existingManufacturer.orElse(new Manufacturer());
                   
                    manufacturer.setBrandName(request.getBrandName());
                    manufacturer.setBrandWebsite(request.getBrandWebsite());
                    manufacturer.setUsername(request.getUsername());
                    manufacturer.setMobileNo(request.getMobileNo());
                    manufacturer.setFlag(false);
                    manufacturerService.save(manufacturer);
                    break;
                    
                case ADMIN:
                    break;

                default:
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(new ApiResponse("error", "Invalid role!", null));
            }

            // Generate JWT Token for the user
            String token = jwtUtil.generateToken(user.getUsername());
            AuthResponse authResponse = new AuthResponse(user.getId(),user.getUsername(), token, user.getRole());

            String message = isNewUser ? "User registered successfully!" : "User updated successfully!";
            return ResponseEntity.ok(new ApiResponse("success", message, authResponse));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }



    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest authRequest) {
        try {
            // Fetch user by username and role
            Optional<User> optionalUser = userRepository.findByUsernameAndRole(authRequest.getUsername(), authRequest.getRole());

            if (!optionalUser.isPresent()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ApiResponse("error", "Invalid username or role", null));
            }

            User user = optionalUser.get();

            // Authenticate password 
            if (!passwordEncoder.matches(authRequest.getPassword(), user.getPassword())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ApiResponse("error", "Invalid password", null));
            }

            // Generate JWT token
            String token = jwtUtil.generateToken(user.getUsername());

            // Return only the matching user record along with the token
            UserResponse userResponse = new UserResponse(user.getId(), user.getUsername(), user.getMobileNo(), user.getRole(), token);

            return ResponseEntity.ok(new ApiResponse("Success", "Login successful!", userResponse));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
        }
    }

    

}

