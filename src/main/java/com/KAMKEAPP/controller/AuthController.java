package com.KAMKEAPP.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.AuthRequest;
import com.KAMKEAPP.DTOs.RegistrationRequest;
import com.KAMKEAPP.DTOs.UserResponse;
import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.securityConfig.JwtUtil;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.OtpService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import com.KAMKEAPP.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	@Autowired	private AuthenticationManager authenticationManager;

	@Autowired	private JwtUtil jwtUtil;

	@Autowired	private PasswordEncoder passwordEncoder;

	@Autowired	private UserService userDetailsService;

	@Autowired	private UserRepository userRepository;

	@Autowired	private CustomerService customerService;

	@Autowired	private ManufacturerService manufacturerService;

	@Autowired	private SellerService sellerService;

	@Autowired private ServiceProviderService serviceProviderService;
	
	@Autowired private OtpService otpService;

	@PostMapping("/registerOrUpdate")
	public ResponseEntity<ApiResponse> registerOrUpdateUser(@RequestBody RegistrationRequest request) {
	    try {
	        User user;

	        if (request.getId() > 0) {
	            Optional<User> existingUser = userDetailsService.findById(request.getId());
	            if (existingUser.isPresent()) {
	                user = existingUser.get();

	                // Check if username + role is already taken by another user
	                Optional<User> userWithSameUsername = userDetailsService.findByUsername(request.getUsername());
	                if (userWithSameUsername.isPresent() && !userWithSameUsername.get().getId().equals(request.getId())) {
	                    return ResponseEntity.status(HttpStatus.CONFLICT)
	                            .body(new ApiResponse("error", "Username already exist.Try diffrent combination", null));
	                }

	                // Check if mobile number is already taken by another user
	                Optional<User> userWithSameMobileAndRole = userDetailsService.findByMobileNoAndRole(request.getMobileNo(),request.getRole());
	                if (userWithSameMobileAndRole.isPresent() && !userWithSameMobileAndRole.get().getId().equals(request.getId())) {
	                    return ResponseEntity.status(HttpStatus.CONFLICT)
	                            .body(new ApiResponse("error", "Mobile number already registered with user.", null));
	                }
	                
	                // Update fields
	                user.setUsername(request.getUsername());
	                user.setMobileNo(request.getMobileNo());
	                user.setRole(request.getRole());

	                if (request.getPassword() != null && !request.getPassword().isEmpty()) {
	                    user.setPassword(passwordEncoder.encode(request.getPassword()));
	                }

	                userDetailsService.save(user);
	                updateRoleSpecificTable(request);

	            } else {
	                return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                        .body(new ApiResponse("error", "User not found for the provided ID.", null));
	            }
	        } else {
	            // New registration
                Optional<User> userWithSameUsername = userDetailsService.findByUsername(request.getUsername());
                if (userWithSameUsername.isPresent() && !userWithSameUsername.get().getId().equals(request.getId())) {
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                            .body(new ApiResponse("error", "Username already exist.Try diffrent combination", null));
                }

                // Check if mobile number is already taken by another user
                Optional<User> userWithSameMobileAndRole = userDetailsService.findByMobileNoAndRole(request.getMobileNo(),request.getRole());
                if (userWithSameMobileAndRole.isPresent() && !userWithSameMobileAndRole.get().getId().equals(request.getId())) {
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                            .body(new ApiResponse("error", "Mobile number already registered.", null));
                }
	            user = new User();
	            user.setUsername(request.getUsername());
	            user.setPassword(passwordEncoder.encode(request.getPassword()));
	            user.setMobileNo(request.getMobileNo());
	            user.setRole(request.getRole());

	            userDetailsService.save(user);
	            updateRoleSpecificTable(request);
	        }

	        // Generate token
	        String token = jwtUtil.generateToken(user.getUsername());

	        // Prepare response
	        UserResponse userResponse = new UserResponse(
	                user.getId(), user.getUsername(), user.getMobileNo(), user.getRole(), token
	        );

	        switch (user.getRole()) {
	            case CUSTOMER:
	                customerService.findByUsername(user.getUsername()).ifPresent(userResponse::setCustomer);
	                break;
	            case SERVICE_PROVIDER:
	                serviceProviderService.findByUsername(user.getUsername()).ifPresent(userResponse::setServiceProvider);
	                break;
	            case SELLER:
	                sellerService.findByUsername(user.getUsername()).ifPresent(userResponse::setSeller);
	                break;
	            case MANUFACTURER:
	                manufacturerService.findByUsername(user.getUsername()).ifPresent(userResponse::setManufacturer);
	                break;
	            default:
	                break;
	        }

	        return ResponseEntity.ok(new ApiResponse("success", "User registered/updated successfully!", userResponse));

	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
	    }
	}

	private void updateRoleSpecificTable(RegistrationRequest request) {
		switch (request.getRole()) {
		case CUSTOMER:
			Optional<Customer> existingCustomer = customerService.findByUsername(request.getUsername());
			Customer customer = existingCustomer.orElse(new Customer());
			customer.setUsername(request.getUsername());
			customer.setName(request.getName());
			customer.setMobileNo(request.getMobileNo());
			customer.setAddress(request.getAddress());
			customer.setEmail(request.getEmail());
			customer.setFlag(true);
			customerService.save(customer);
			break;

		case SERVICE_PROVIDER:
			Optional<ServiceProvider> existingProvider = serviceProviderService.findByUsername(request.getUsername());
			ServiceProvider serviceProvider = existingProvider.orElse(new ServiceProvider());
			serviceProvider.setUsername(request.getUsername());
			serviceProvider.setName(request.getName());
			serviceProvider.setMobileNo(request.getMobileNo());
			serviceProvider.setAddress(request.getAddress());
			serviceProvider.setEmail(request.getEmail());
			serviceProvider.setFlag(false);

			// Add service provider specific fields
			serviceProvider.setTypeOfProfession(request.getTypeOfProfession());
			serviceProvider.setModeOfService(request.getModeOfService());
			serviceProvider.setTeamOf(request.getTeamOf());
			serviceProvider.setGender(request.getGender());
			serviceProvider.setProviderName(request.getProviderName());
			serviceProvider.setAvailibility(request.getAvailibility());

			serviceProviderService.save(serviceProvider);
			break;

		case SELLER:
			Optional<Seller> existingSeller = sellerService.findByUsername(request.getUsername());
			Seller seller = existingSeller.orElse(new Seller());
			seller.setUsername(request.getUsername());
			seller.setName(request.getName());
			seller.setMobileNo(request.getMobileNo());
			seller.setEmail(request.getEmail());
			seller.setAddress(request.getAddress());
			seller.setFlag(true);

			seller.setSellerType(request.getSellerType());
			seller.setShopName(request.getShopName());
			seller.setShopOpenTime(request.getShopOpenTime());
			seller.setShopCloseTime(request.getShopCloseTime());

			sellerService.save(seller);
			break;

		case MANUFACTURER:
			Optional<Manufacturer> existingManufacturer = manufacturerService.findByUsername(request.getUsername());
			Manufacturer manufacturer = existingManufacturer.orElse(new Manufacturer());
			manufacturer.setUsername(request.getUsername());
			manufacturer.setName(request.getName());
			manufacturer.setMobileNo(request.getMobileNo());
			manufacturer.setEmail(request.getEmail());
			manufacturer.setAddress(request.getAddress());
			manufacturer.setFlag(true);

			manufacturerService.save(manufacturer);
			break;

		case ADMIN:
			// For admin, no role-specific table updates are needed.
			break;

		default:
			throw new IllegalArgumentException("Invalid role: " + request.getRole());
		}
	}
	
	 /**
     * Sends OTP to a mobile number
     */
    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@RequestParam String mobileNo) {
        boolean sent = otpService.sendOtp(mobileNo);
        return sent
                ? ResponseEntity.ok(new ApiResponse("success", "OTP sent successfully", null))
                : ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Failed to send OTP", null));
    }

    /**
     * Unified login with either (username + password) OR (mobileNo + OTP)
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest authRequest) {
        try {
        	System.out.println("AuthRequest received: " + authRequest);
        	System.out.println("Role: " + authRequest.getRole());
        	System.out.println("Mobile: " + authRequest.getMobileNo());
        	System.out.println("OTP: " + authRequest.getOtp());

            User user;

            // Login using username + password
            if (authRequest.getUsername() != null && authRequest.getPassword() != null) {
                Optional<User> optionalUser = userRepository.findByUsernameAndRole(authRequest.getUsername(), authRequest.getRole());
                if (optionalUser.isEmpty() || !passwordEncoder.matches(authRequest.getPassword(), optionalUser.get().getPassword())) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(new ApiResponse("error", "Invalid username or password", null));
                }
                user = optionalUser.get();

            // Login using mobileNo + OTP
            } else if (authRequest.getMobileNo() != null && authRequest.getOtp() != null) {
                Optional<User> optionalUser = userRepository.findByMobileNoAndRole(authRequest.getMobileNo(), authRequest.getRole());
                if (optionalUser.isEmpty() || !otpService.verifyOtp(authRequest.getMobileNo(), authRequest.getOtp())) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(new ApiResponse("error", "Invalid mobile number or OTP", null));
                }
                user = optionalUser.get();

            } else {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse("error", "Provide either (username+password) or (mobileNo+otp)", null));
            }

            // Generate JWT Token
            String token = jwtUtil.generateToken(user.getUsername());

            // Prepare response
            UserResponse userResponse = new UserResponse(
                    user.getId(), user.getUsername(), user.getMobileNo(), user.getRole(), token
            );

            System.out.println("Incoming role: " + authRequest.getRole());

	        switch (user.getRole()) {
	            case CUSTOMER:
	                customerService.findByUsername(user.getUsername()).ifPresent(userResponse::setCustomer);
	                break;
	            case SERVICE_PROVIDER:
	                serviceProviderService.findByUsername(user.getUsername()).ifPresent(userResponse::setServiceProvider);
	                break;
	            case SELLER:
	                sellerService.findByUsername(user.getUsername()).ifPresent(userResponse::setSeller);
	                break;
	            case MANUFACTURER:
	                manufacturerService.findByUsername(user.getUsername()).ifPresent(userResponse::setManufacturer);
	                break;
	            default:
	                break;
	        }

	        return ResponseEntity.ok(new ApiResponse("success", "Login successful!", userResponse));
	    } catch (Exception e) {
	        e.printStackTrace(); // Important: this logs the exact error to catalina.out
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
	    }

	}

}