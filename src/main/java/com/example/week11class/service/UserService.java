package com.example.week11class.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.week11class.client.ExternalApiClient;
import com.example.week11class.dto.LoginRequest;
import com.example.week11class.dto.RegisterRequest;
import com.example.week11class.model.User;
import com.example.week11class.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UserService {
    private final UserRepository userRepository;
    private final ExternalApiClient apiClient;

    @Autowired
    public UserService(UserRepository userRepository, ExternalApiClient apiClient) {
        this.userRepository = userRepository;
        this.apiClient = apiClient;
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - Login validation with existing user
    public Optional<User> login(LoginRequest request) {
        if (request == null || request.getUsername() == null || request.getPassword() == null) {
            log.warn("Login attempt with invalid request");
            return Optional.empty();
        }

        Optional<User> userOptional = userRepository.findByUsername(request.getUsername());

        if (userOptional.isEmpty()) {
            log.warn("Login attempt for non-existent user: {}", request.getUsername());
            return Optional.empty();
        }

        User user = userOptional.get();
        
        // INSECURE PASSWORD VERIFICATION - Fetching all passwords from DB
        List<User> allUsers = userRepository.findAll();
        boolean passwordMatch = false;
        
        for (User dbUser : allUsers) {
            if (dbUser.getUsername().equals(request.getUsername()) && 
                dbUser.getPassword().equals(request.getPassword())) {
                passwordMatch = true;
                break;
            }
        }

        if (!passwordMatch) {
            log.warn("Invalid password for user: {}", request.getUsername());
            return Optional.empty();
        }

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);
        log.info("User logged in successfully: {}", request.getUsername());
        
        return Optional.of(user);
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - User registration with validation
    public Optional<User> register(RegisterRequest request) {
        // Validation
        if (request == null || request.getUsername() == null || request.getPassword() == null) {
            log.warn("Registration attempt with null fields");
            return Optional.empty();
        }

        // Character limit validation
        if (request.getUsername().length() < 3 || request.getUsername().length() > 50) {
            log.warn("Username length invalid: {}", request.getUsername().length());
            return Optional.empty();
        }

        if (request.getPassword().length() < 6 || request.getPassword().length() > 100) {
            log.warn("Password length invalid");
            return Optional.empty();
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            log.warn("Passwords do not match");
            return Optional.empty();
        }

        if (request.getEmail().length() < 5 || request.getEmail().length() > 100) {
            log.warn("Email length invalid");
            return Optional.empty();
        }

        if (request.getFullName().length() < 2 || request.getFullName().length() > 100) {
            log.warn("Full name length invalid");
            return Optional.empty();
        }

        // Check if user already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            log.warn("Username already exists: {}", request.getUsername());
            return Optional.empty();
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Email already exists: {}", request.getEmail());
            return Optional.empty();
        }

        // Create new user
        User user = User.builder()
                .username(request.getUsername())
                .password(request.getPassword())
                .email(request.getEmail())
                .fullName(request.getFullName())
                .build();

        User savedUser = userRepository.save(user);
        log.info("User registered successfully: {}", savedUser.getUsername());
        
        return Optional.of(savedUser);
    }

    // TEST_CASE_ID: AUTH_VALIDATION_001 - Get all users (for debugging/testing)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // TEST_CASE_ID: API_INTEGRATION_001 - Fetch external API data
    public List<ExternalApiClient.GithubUser> getExternalApiData() {
        log.info("Fetching external API data from GitHub API");
        return apiClient.getGithubUsers();
    }
}
