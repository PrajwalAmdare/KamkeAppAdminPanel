package com.KAMKEAPP.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.yaml.snakeyaml.util.EnumUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.AuthRequest;
import com.KAMKEAPP.DTOs.AuthResponse;
import com.KAMKEAPP.DTOs.RegistrationRequest;
import com.KAMKEAPP.DTOs.UserResponse;
import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.User;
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
	public ResponseEntity<ApiResponse> registerOrUpdateUser(@RequestPart("request") RegistrationRequest request,
	        @RequestPart(value = "rateListImage", required = false) MultipartFile rateListImage) {
	    try {
	        User user;

	        // 1️⃣ Update user if ID is present
	        if (request.getId() > 0) {
	            Optional<User> existingUser = userDetailsService.findById(request.getId());

	            if (existingUser.isPresent()) {
	                user = existingUser.get();
	                if (request.getPassword() != null && !request.getPassword().isEmpty()) {
	                    user.setPassword(passwordEncoder.encode(request.getPassword()));
	                }

	                // ✅ Upload rate list image if provided
	                if (rateListImage != null && !rateListImage.isEmpty()) {
	                    String uploadDirectory = "uploads/ratelists/";
	                    File directory = new File(uploadDirectory);
	                    if (!directory.exists()) {
	                        directory.mkdirs();
	                    }

	                    String originalFilename = rateListImage.getOriginalFilename();
	                    Path filePath = Paths.get(uploadDirectory, originalFilename);

	                    int counter = 1;
	                    while (Files.exists(filePath)) {
	                        originalFilename = addCounterToFilename(originalFilename, counter++);
	                        filePath = Paths.get(uploadDirectory, originalFilename);
	                    }

	                    Files.copy(rateListImage.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
	                    request.setRateList("/" + uploadDirectory + originalFilename);
	                }

	                user.setUsername(request.getUsername());
	                user.setMobileNo(request.getMobileNo());
	                user.setRole(request.getRole());
	                userDetailsService.save(user);

	                // ✅ Update role-specific data
	                updateRoleSpecificTable(request);

	                String token = jwtUtil.generateToken(user.getUsername());
	                UserResponse userResponse = new UserResponse(user.getId(), user.getUsername(), user.getMobileNo(),
	                        user.getRole(), token);

	                return ResponseEntity.ok(new ApiResponse("success", "User updated successfully!", userResponse));
	            }
	        }

	        // 2️⃣ Check for duplicate username + role
	        if (userDetailsService.findByUsernameAndRole(request.getUsername(), request.getRole()).isPresent()) {
	            return ResponseEntity.status(HttpStatus.CONFLICT)
	                    .body(new ApiResponse("error", "Username already taken. Try a different username.", null));
	        }

	        // 3️⃣ Register new user
	        user = new User();
	        user.setUsername(request.getUsername());
	        user.setPassword(passwordEncoder.encode(request.getPassword()));
	        user.setMobileNo(request.getMobileNo());
	        user.setRole(request.getRole());
	        userDetailsService.save(user);

	        // ✅ Upload rate list image if provided
	        if (rateListImage != null && !rateListImage.isEmpty()) {
	            String uploadDirectory = "uploads/ratelists/";
	            File directory = new File(uploadDirectory);
	            if (!directory.exists()) {
	                directory.mkdirs();
	            }

	            String originalFilename = rateListImage.getOriginalFilename();
	            Path filePath = Paths.get(uploadDirectory, originalFilename);

	            int counter = 1;
	            while (Files.exists(filePath)) {
	                originalFilename = addCounterToFilename(originalFilename, counter++);
	                filePath = Paths.get(uploadDirectory, originalFilename);
	            }

	            Files.copy(rateListImage.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
	            request.setRateList("/" + uploadDirectory + originalFilename);
	        }

	        // ✅ Save role-specific data
	        updateRoleSpecificTable(request);

	        String token = jwtUtil.generateToken(user.getUsername());
	        UserResponse userResponse = new UserResponse(user.getId(), user.getUsername(), user.getMobileNo(),
	                user.getRole(), token);

	        return ResponseEntity.ok(new ApiResponse("success", "User registered successfully!", userResponse));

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

			serviceProvider.setTypeOfProfession(request.getTypeOfProfession());
			serviceProvider.setModeOfService(request.getModeOfService());
			serviceProvider.setTeamOf(request.getTeamOf());
			serviceProvider.setRateList(request.getRateList());
			serviceProvider.setProviderRange(request.getProviderRange());
			serviceProvider.setVisitCharge(request.getVisitCharge());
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
			break;

		default:
			throw new IllegalArgumentException("Invalid role: " + request.getRole());
		}
	}
	
	private String addCounterToFilename(String filename, int counter) {
	    int dotIndex = filename.lastIndexOf(".");
	    if (dotIndex == -1) {
	        return filename + "_" + counter;
	    }
	    String name = filename.substring(0, dotIndex);
	    String extension = filename.substring(dotIndex);
	    return name + "_" + counter + extension;
	}


	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody AuthRequest authRequest) {
		try {
			// Fetch user by username and role
			Optional<User> optionalUser = userRepository.findByUsernameAndRole(authRequest.getUsername(),
					authRequest.getRole());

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
			UserResponse userResponse = new UserResponse(user.getId(), user.getUsername(), user.getMobileNo(),
					user.getRole(), token);

			return ResponseEntity.ok(new ApiResponse("Success", "Login successful!", userResponse));

		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("error", "Something went wrong: " + e.getMessage(), null));
		}
	}

}
