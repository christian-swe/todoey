package com.todoey.controller;

import com.todoey.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * AuthController — handles user registration, login, and logout pages.
 *
 * Login POST is handled automatically by Spring Security (SecurityConfig).
 * Logout POST is handled automatically by Spring Security.
 * This controller only manages the GET pages and registration POST.
 */
@Controller
public class AuthController {

    private final UserService userService;

    @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // -------------------------------------------------------------------------
    // Login
    // -------------------------------------------------------------------------

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", "Invalid username or password.");
        }
        if (logout != null) {
            model.addAttribute("logoutMessage", "You have been logged out.");
        }
        return "auth/login";
    }

    // -------------------------------------------------------------------------
    // Register
    // -------------------------------------------------------------------------

    @GetMapping("/register")
    public String registerPage() {
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String username,
                               @RequestParam String email,
                               @RequestParam String password,
                               @RequestParam String confirmPassword,
                               Model model) {
        // Validation
        if (!password.equals(confirmPassword)) {
            model.addAttribute("errorMessage", "Passwords do not match.");
            return "auth/register";
        }
        if (password.length() < 6) {
            model.addAttribute("errorMessage", "Password must be at least 6 characters.");
            return "auth/register";
        }
        if (userService.usernameExists(username)) {
            model.addAttribute("errorMessage", "Username is already taken.");
            return "auth/register";
        }
        if (userService.emailExists(email)) {
            model.addAttribute("errorMessage", "Email is already registered.");
            return "auth/register";
        }

        try {
            userService.registerUser(username, email, password);
            return "redirect:/login?registered=true";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Registration failed. Please try again.");
            return "auth/register";
        }
    }

    // -------------------------------------------------------------------------
    // Root redirect
    // -------------------------------------------------------------------------

    @GetMapping("/")
    public String root() {
        return "redirect:/tasks";
    }
}
