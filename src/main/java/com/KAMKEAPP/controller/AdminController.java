package com.KAMKEAPP.controller;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminController {

    

    // Show Login Page
    @GetMapping("/admin/login")
    public String showLoginPage() {
        return "login";
    }


    // Show Admin Dashboard (Only if logged in)
    @GetMapping("/admin/dashboard")
    public String adminDashboard(HttpSession session) {
        if (session.getAttribute("adminUser") == null) {
            return "redirect:/admin/login"; // Redirect to login if not logged in
        }
        return "admin"; // Show admin.jsp
    }

    // Logout Admin
    @GetMapping("/admin/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login"; // Redirect to login page
    }
}
