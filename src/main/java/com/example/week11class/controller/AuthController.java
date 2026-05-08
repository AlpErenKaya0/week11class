package com.example.week11class.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.week11class.dto.LoginRequest;
import com.example.week11class.dto.RegisterRequest;
import com.example.week11class.model.User;
import com.example.week11class.service.UserService;

import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequestMapping("/auth")
public class AuthController {
    private final UserService userService;

    @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("loginRequest", new LoginRequest());
        return "login";
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - Handle login form submission
    @PostMapping("/login")
    public String login(@ModelAttribute LoginRequest request, 
                        HttpSession session, 
                        Model model) {
        Optional<User> userOptional = userService.login(request);
        
        if (userOptional.isPresent()) {
            session.setAttribute("user", userOptional.get());
            session.setAttribute("userId", userOptional.get().getId());
            session.setAttribute("username", userOptional.get().getUsername());
            log.info("User logged in: {}", request.getUsername());
            return "redirect:/dashboard";
        } else {
            model.addAttribute("error", "Invalid username or password");
            model.addAttribute("loginRequest", request);
            log.warn("Login failed for user: {}", request.getUsername());
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "register";
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - Handle registration form submission
    @PostMapping("/register")
    public String register(@ModelAttribute RegisterRequest request, Model model) {
        Optional<User> userOptional = userService.register(request);
        
        if (userOptional.isPresent()) {
            log.info("User registered successfully: {}", request.getUsername());
            model.addAttribute("message", "Registration successful! Please login.");
            return "redirect:/auth/login";
        } else {
            model.addAttribute("error", "Registration failed. Please check your inputs.");
            model.addAttribute("registerRequest", request);
            log.warn("Registration failed for user: {}", request.getUsername());
            return "register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        log.info("User logged out");
        return "redirect:/auth/login";
    }

    // TEST_CASE_ID: AUTH_VALIDATION_001 - API endpoint for retrieving all users (for testing)
    @GetMapping("/api/users")
    @ResponseBody
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/api/user/{id}")
    @ResponseBody
    public Optional<User> getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }
}
