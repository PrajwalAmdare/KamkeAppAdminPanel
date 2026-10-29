/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.servlet.http.HttpServletRequest
 *  org.springframework.security.core.Authentication
 *  org.springframework.security.core.GrantedAuthority
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.GetMapping
 */
package com.KAMKEAPP.controller;

import javax.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class JspViewController {
    @GetMapping(value={"/"})
    public String getIndex() {
        return "adminLogin";
    }

    @GetMapping(value={"/login"})
    public String getLogin() {
        return "adminLogin";
    }

    @GetMapping(value={"/logout"})
    public String logout(HttpServletRequest request) {
        request.getSession().invalidate();
        return "redirect:/login";
    }

    @GetMapping(value={"/brand"})
    public String getBrand() {
        return "brand";
    }

    @GetMapping(value={"/index"})
    public String getindex() {
        return "index";
    }

    @GetMapping(value={"/dashboard"})
    public String dashboard(Model model, Authentication authentication) {
        String role = ((GrantedAuthority)authentication.getAuthorities().iterator().next()).getAuthority();
        model.addAttribute("role", role);
        return "dashboard";
    }

    @GetMapping(value={"/membership"})
    public String membershipPage() {
        return "membership-plans";
    }

    @GetMapping(value={"/pushNotification"})
    public String pushNotificationPage() {
        return "partnerNotifications";
    }

    @GetMapping(value={"/customerSettings"})
    public String appsettino() {
        return "customerSettings";
    }

    @GetMapping(value={"/serviceProviderSettings"})
    public String serviceDropdown() {
        return "serviceProviderSettings";
    }

    @GetMapping(value={"/bannerImage"})
    public String bannerImage() {
        return "bannerImage";
    }

    @GetMapping(value={"/listOfServiceProvider"})
    public String getListOfServiceProvider() {
        return "listOfServiceProvider";
    }

    @GetMapping(value={"/listOfSeller"})
    public String getListOfSeller() {
        return "listOfSeller";
    }

    @GetMapping(value={"/listOfManufactuere"})
    public String getListOfManufacturer() {
        return "listOfManufactuere";
    }

    @GetMapping(value={"/listOfCustomer"})
    public String getListOfCustomer() {
        return "listOfCustomer";
    }

    @GetMapping(value={"/verifiedServiceProvider"})
    public String verifiedServiceProvider() {
        return "verifiedServiceProvider";
    }

    @GetMapping(value={"/unverifiedServiceProvider"})
    public String unverifiedServiceProvider() {
        return "unverifiedServiceProvider";
    }

    @GetMapping(value={"/verifiedBomfg"})
    public String verifiedBomfg() {
        return "verifiedBomfg";
    }

    @GetMapping(value={"/unverifiedBomfg"})
    public String unverifiedBomfg() {
        return "unverifiedBomfg";
    }

    @GetMapping(value={"/verifiedSellers"})
    public String verifiedSellers() {
        return "verifiedSellers";
    }

    @GetMapping(value={"/unverifiedSellers"})
    public String unverifiedSellers() {
        return "unverifiedSellers";
    }

    @GetMapping(value={"/otherMasterSetting"})
    public String otherMasterSetting() {
        return "otherMasterSetting";
    }

    @GetMapping(value={"/quoteRequestForm"})
    public String quoteRequestForm() {
        return "quoteRequestForm";
    }

    @GetMapping(value={"/analytics"})
    public String analyticsPage() {
        return "analytics";
    }

    @GetMapping(value={"/partnerOverview", "/partnerMembers"})
    public String partnerOverview() {
        return "partnerOverview";
    }

    @GetMapping(value={"/partnerCodeReport"})
    public String partnerCodeReport() {
        return "partnerCodeReport";
    }

    @GetMapping(value={"/partnerServices"})
    public String partnerServices() {
        return "partnerServices";
    }

    @GetMapping(value={"/partnerNotifications"})
    public String partnerNotifications() {
        return "partnerNotifications";
    }

    @GetMapping(value={"/partnerRevenue"})
    public String partnerRevenue() {
        return "partnerRevenue";
    }

    @GetMapping(value={"/partnerWithdrawalsSettings", "/partnerWithdrawals", "/partnerSettings", "/withdrawals", "/settings"})
    public String partnerWithdrawalsSettings() {
        return "partnerWithdrawalsSettings";
    }
}


