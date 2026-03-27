package com.ats.ats.controller;

import com.ats.ats.entity.User;
import com.ats.ats.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private UserRepository repo;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    
    // Secret key for admin creation - change this to your own secret
    @Value("${admin.secret.key:admin123}")
    private String adminSecretKey;

    @GetMapping("/signup")
    public String signupPage() {
        return "signup";
    }

    @PostMapping("/signup")
    public String register(@RequestParam String username,
                           @RequestParam String password) {

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("ROLE_USER");

        repo.save(user);

        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
    
    // Admin creation page
    @GetMapping("/admin/create")
    public String createAdminPage() {
        return "create-admin";
    }
    
    // Handle admin creation
    @PostMapping("/admin/create")
    public String createAdmin(@RequestParam String username,
                              @RequestParam String password,
                              @RequestParam String secretKey,
                              Model model) {
        
        // Verify secret key
        if (!adminSecretKey.equals(secretKey)) {
            model.addAttribute("message", "Invalid secret key!");
            return "create-admin";
        }
        
        // Check if user already exists
        if (repo.findByUsername(username).isPresent()) {
            model.addAttribute("message", "Username already exists!");
            return "create-admin";
        }
        
        // Create admin user
        User admin = new User();
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole("ROLE_ADMIN");
        
        repo.save(admin);
        
        model.addAttribute("message", "Admin created successfully! Login now.");
        return "create-admin";
    }
}
