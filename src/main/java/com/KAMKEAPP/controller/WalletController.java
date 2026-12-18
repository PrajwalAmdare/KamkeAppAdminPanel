package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.WalletWithdrawalRequestDTO;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.WithdrawalRequest;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.service.UserResolutionService;
import com.KAMKEAPP.service.WalletService;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wallet")
@PreAuthorize("hasAnyAuthority('SERVICE_PROVIDER', 'ROLE_SERVICE_PROVIDER', 'SELLER', 'ROLE_SELLER', 'MANUFACTURER', 'ROLE_MANUFACTURER')")
public class WalletController {
    private final WalletService walletService;
    private final UserRepository userRepository;

    @Autowired(required = false)
    private UserResolutionService userResolutionService;

    public WalletController(WalletService walletService, UserRepository userRepository) {
        this.walletService = walletService;
        this.userRepository = userRepository;
    }

    @PostMapping("/withdraw")
    public ResponseEntity<WithdrawalRequest> withdraw(@Valid @RequestBody WalletWithdrawalRequestDTO request,
            Authentication authentication) {
        User user = (userResolutionService != null
                ? userResolutionService.resolveFromAuthentication(authentication)
                : userRepository.findByUsername(authentication.getName()))
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        return ResponseEntity.ok(walletService.withdraw(user.getId(), request.getAmount()));
    }
}
