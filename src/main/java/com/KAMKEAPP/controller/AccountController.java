package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.service.AccountDeletionService;
import com.KAMKEAPP.service.OtpService;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account")
@PreAuthorize("isAuthenticated()")
public class AccountController {

    private final UserRepository userRepository;
    private final OtpService otpService;
    private final AccountDeletionService accountDeletionService;

    public AccountController(UserRepository userRepository, OtpService otpService,
            AccountDeletionService accountDeletionService) {
        this.userRepository = userRepository;
        this.otpService = otpService;
        this.accountDeletionService = accountDeletionService;
    }

    @PostMapping("/send-delete-otp")
    public ResponseEntity<ApiResponse> sendDeleteOtp(Authentication authentication) {
        User user = currentUser(authentication);
        if (user.getMobileNo() == null || user.getMobileNo().trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse("error", "No mobile number available for this account.", null));
        }

        boolean sent = otpService.sendOtp(user.getMobileNo(), user.getRole());
        if (!sent) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Failed to send OTP to your registered mobile number.", null));
        }

        return ResponseEntity.ok(new ApiResponse("success", "OTP sent successfully.", null));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse> deleteCurrentAccount(@RequestBody(required = false) Map<String, String> payload,
            Authentication authentication) {
        User user = currentUser(authentication);
        String otp = payload == null ? null : payload.get("otp");

        if (otp == null || otp.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", "OTP is required to delete your account.", null));
        }

        if (!otpService.verifyOtp(user.getMobileNo(), otp, user.getRole())) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", "Invalid or expired OTP.", null));
        }

        try {
            accountDeletionService.deleteByUser(user);
            return ResponseEntity.ok(new ApiResponse("success", "Your account has been deleted successfully.", null));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("error", e.getMessage(), null));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiResponse("error", e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Unable to delete account right now.", null));
        }
    }

    @Autowired(required = false)
    private com.KAMKEAPP.service.UserResolutionService userResolutionService;

    private User currentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("Authentication is required.");
        }
        if (userResolutionService != null) {
            return userResolutionService.resolveFromAuthentication(authentication)
                    .orElseThrow(() -> new NoSuchElementException("User not found."));
        }
        Optional<User> user = userRepository.findFirstByUsernameOrderByIdDesc(authentication.getName());
        if (!user.isPresent()) {
            user = userRepository.findByUsername(authentication.getName());
        }
        return user.orElseThrow(() -> new NoSuchElementException("User not found."));
    }
}
