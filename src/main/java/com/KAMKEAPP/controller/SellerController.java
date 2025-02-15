package com.KAMKEAPP.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/seller")
@PreAuthorize("hasAuthority('SELLER')")
public class SellerController {

    @GetMapping("/dashboard")
    public String dashboard() {
        return "Welcome Seller!";
    }
}

