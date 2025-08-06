package com.furqan.crud_demo_inventory.controller;

import com.furqan.crud_demo_inventory.entity.User;
import com.furqan.crud_demo_inventory.repository.UserRepository;
import com.furqan.crud_demo_inventory.service.EmailService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@Controller
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @GetMapping("/signup")
    public String showSignupForm(Model model) {
        model.addAttribute("user", new User());
        return "signup";
    }

    @PostMapping("/signup")
    public String processSignup(@ModelAttribute User user, HttpServletRequest request) {
        user.setEnabled(false);
        user.setVerificationToken(UUID.randomUUID().toString());

        // Hash password (use BCrypt ideally)
        user.setPassword(user.getPassword()); // Replace with encoded password
        userRepository.save(user);

        String siteURL = request.getRequestURL().toString().replace(request.getServletPath(), "");
        emailService.sendVerificationEmail(user, siteURL);

        return "redirect:/signup?success";
    }

    @GetMapping("/verify")
    public String verifyUser(@RequestParam("token") String token) {
        User user = userRepository.findByVerificationToken(token);
        if (user != null) {
            user.setEnabled(true);
            user.setVerificationToken(null);
            userRepository.save(user);
            return "verify-success";
        } else {
            return "verify-fail";
        }
    }
}

