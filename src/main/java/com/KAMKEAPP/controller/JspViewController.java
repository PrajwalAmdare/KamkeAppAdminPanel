package com.KAMKEAPP.controller;


import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class JspViewController {

    @GetMapping("/")
    public String getIndex() {
        return "index";
    }
    
    @GetMapping("/login")
    public String getLogin() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        model.addAttribute("role", role);
        return "dashboard";
    }
}
