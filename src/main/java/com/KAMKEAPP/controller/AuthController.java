package com.KAMKEAPP.controller;

import java.util.Map;
import java.util.Optional;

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
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.securityConfig.JwtUtil;
import com.KAMKEAPP.service.CustomUserDetailsService;
import com.KAMKEAPP.service.SmsService;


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
    private CustomUserDetailsService userDetailsService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private SmsService otpService;
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> registerUser(@RequestBody User user) {
        try {
            if (userRepository.findByUsername(user.getUsername()).isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(new ApiResponse("error", "User already exists!", null));
            }

            user.setPassword(passwordEncoder.encode(user.getPassword()));
            userRepository.save(user);

            String token = jwtUtil.generateToken(user.getUsername());

            // Creating response with token and username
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
    
    
 // Generate and send OTP
    @PostMapping("/sendOtp")
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> request) {
        String mobile = request.get("mobile");
        if (mobile == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Mobile number is required"));
        }
        String otp = otpService.generateOtp(mobile);
        return ResponseEntity.ok(Map.of("message", "OTP sent successfully", "otp", otp));
    }


    // Validate OTP
    @PostMapping("/verifyOtp")
    public ResponseEntity<?> verifyOtp(@RequestParam String mobile, @RequestParam String otp) {
        if (otpService.validateOtp(mobile, otp)) {
            otpService.deleteOtp(mobile); // Delete OTP after successful verification
            return ResponseEntity.ok(Map.of("message", "OTP verified successfully"));
        } else {
            return ResponseEntity.status(400).body(Map.of("message", "Invalid or expired OTP"));
        }
    }

}

