package com.KAMKEAPP.controller;


import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
public class JspViewController {

    @GetMapping("/")
    public String getIndex() {
        return "index";
    }
        
    @GetMapping("/brand")
    public String getBrand() {
        return "brand";
    }
    
    @GetMapping("/index")
    public String getindex() {
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        model.addAttribute("role", role);
        return "dashboard";
    }
    
    @GetMapping("/listOfServiceProvider")
    public String getListOfServiceProvider() {
        return "listOfServiceProvider";
    }
    
    @GetMapping("/listOfSeller")
    public String getListOfSeller() {
        return "listOfSeller";
    }
    
    @GetMapping("/listOfManufactuere")
    public String getListOfManufacturer() {
        return "listOfManufactuere";
    }
    
    @GetMapping("/listOfCustomer")
    public String getListOfCustomer() {
        return "listOfCustomer";
    }
    
    @GetMapping("/membership")
    public String membershipPage() {
        return "membership-plans"; // Redirects to JSP page
    }
    
    @GetMapping("/customerSettings")
    public String appsettino() {
        return "customerSettings";
    }
    
    @GetMapping("/serviceProviderSettings")
    public String serviceDropdown() {
        return "serviceProviderSettings";
    }
    
    @GetMapping("/bannerImage")
    public String bannerImage() {
        return "bannerImage";
    }
    
    @GetMapping("/listofsellers")
    public String listOfSeller() {
    	return "listOfSeller";
    }
    
    @GetMapping("/verifiedServiceProvider")
    public String verifiedServiceProvider() {
        return "verifiedServiceProvider";
    }
    
    @GetMapping("/unverifiedServiceProvider")
    public String unverifiedServiceProvider() {
        return "unverifiedServiceProvider";
    }
    
    @GetMapping("/unverifiedBomfg")
    public String unverifiedBomfg() {
        return "unverifiedBomfg";
    }
    
    @GetMapping("/verifiedBomfg")
    public String verifiedBomfg() {
        return "verifiedBomfg";
    }
    
    @GetMapping("/verifiedSellers")
    public String verifiedSellers() {
        return "verifiedSellers";
    }
    
    @GetMapping("/unverifiedSellers")
    public String unverifiedSellers() {
        return "unverifiedSellers";
    }
    
    @GetMapping("/otherMasterSetting")
    public String otherMasterSetting() {
        return "otherMasterSetting";
    }
    
    @GetMapping("/quoteRequestForm")
    public String quoteRequestForm() {
        return "quoteRequestForm";
    }
    
    
    
}
