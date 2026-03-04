package com.electricity.controller;

import com.electricity.entity.User;
import com.electricity.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user, Model model) {
        try {
            // Validate input
            if (user.getUsername() == null || user.getUsername().isEmpty()) {
                model.addAttribute("error", "Username is required");
                return "register";
            }
            if (user.getPassword() == null || user.getPassword().isEmpty()) {
                model.addAttribute("error", "Password is required");
                return "register";
            }
            if (user.getEmail() == null || user.getEmail().isEmpty()) {
                model.addAttribute("error", "Email is required");
                return "register";
            }

            userService.registerUser(user);
            model.addAttribute("success", "Registration successful! Please login.");
            return "register";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        } catch (Exception e) {
            model.addAttribute("error", "Registration failed: " + e.getMessage());
            return "register";
        }
    }

    @GetMapping("/logout")
    public String logout() {
        return "redirect:/";
    }
}
