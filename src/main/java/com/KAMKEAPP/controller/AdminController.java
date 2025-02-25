package com.KAMKEAPP.controller;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminController {

    // Hardcoded admin credentials (Replace with DB check later)
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    // Show Login Page
    @GetMapping("/admin/login")
    public String showLoginPage() {
        return "login";
    }

    // Handle Login Authentication
    @PostMapping("/admin/authenticate")
    public String authenticate(@RequestParam String username, @RequestParam String password,
                               HttpSession session, Model model) {
        if (ADMIN_USERNAME.equals(username) && ADMIN_PASSWORD.equals(password)) {
            session.setAttribute("adminUser", username);
            return "redirect:/admin/dashboard"; // Redirect to dashboard
        } else {
            model.addAttribute("error", "Invalid username or password");
            return "login"; // Stay on login page with error
        }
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
