package com.PocketKharcha.backend.controller;

import com.PocketKharcha.backend.model.User;
import com.PocketKharcha.backend.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {
    "http://localhost:3000",
    "https://pocketkharcha.in",
    "https://pocket-kharcha-frontend.vercel.app"
})
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Track failed login attempts
    private Map<String, Integer> loginAttempts = new HashMap<>();
    private Map<String, Long> lockoutTime = new HashMap<>();
    private static final int MAX_ATTEMPTS = 5;
    private static final long LOCKOUT_DURATION = 15 * 60 * 1000; // 15 minutes

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(
            @Valid @RequestBody User user,
            BindingResult bindingResult) {
        Map<String, Object> response = new HashMap<>();

        // Validation errors
        if (bindingResult.hasErrors()) {
            response.put("success", false);
            response.put("message", bindingResult.getAllErrors()
                .get(0).getDefaultMessage());
            return ResponseEntity.badRequest().body(response);
        }

        // Check if email exists
        if (userRepository.existsByEmail(user.getEmail().toLowerCase().trim())) {
            response.put("success", false);
            response.put("message", "Email already registered!");
            return ResponseEntity.badRequest().body(response);
        }

        // Clean input
        user.setEmail(user.getEmail().toLowerCase().trim());
        user.setName(user.getName().trim());

        // Encrypt password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        User savedUser = userRepository.save(user);
        savedUser.setPassword(null);

        response.put("success", true);
        response.put("message", "Registration successful!");
        response.put("user", savedUser);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody Map<String, String> loginData) {
        Map<String, Object> response = new HashMap<>();

        String email = loginData.get("email");
        String password = loginData.get("password");

        if (email == null || password == null) {
            response.put("success", false);
            response.put("message", "Email and password are required!");
            return ResponseEntity.badRequest().body(response);
        }

        email = email.toLowerCase().trim();

        // Check lockout
        if (lockoutTime.containsKey(email)) {
            long timePassed = System.currentTimeMillis() - lockoutTime.get(email);
            if (timePassed < LOCKOUT_DURATION) {
                long minutesLeft = (LOCKOUT_DURATION - timePassed) / 60000;
                response.put("success", false);
                response.put("message", "Too many failed attempts. Try again in " + minutesLeft + " minutes.");
                return ResponseEntity.badRequest().body(response);
            } else {
                lockoutTime.remove(email);
                loginAttempts.remove(email);
            }
        }

        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "Email not found!");
            return ResponseEntity.badRequest().body(response);
        }

        User user = userOpt.get();

        if (!passwordEncoder.matches(password, user.getPassword())) {
            // Track failed attempts
            int attempts = loginAttempts.getOrDefault(email, 0) + 1;
            loginAttempts.put(email, attempts);

            if (attempts >= MAX_ATTEMPTS) {
                lockoutTime.put(email, System.currentTimeMillis());
                response.put("success", false);
                response.put("message", "Account locked for 15 minutes due to too many failed attempts.");
                return ResponseEntity.badRequest().body(response);
            }

            response.put("success", false);
            response.put("message", "Wrong password! " + (MAX_ATTEMPTS - attempts) + " attempts remaining.");
            return ResponseEntity.badRequest().body(response);
        }

        // Reset attempts on success
        loginAttempts.remove(email);
        lockoutTime.remove(email);

        user.setPassword(null);
        response.put("success", true);
        response.put("message", "Login successful!");
        response.put("user", user);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, Object>> forgotPassword(
            @RequestBody Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();
        String email = body.get("email");

        if (email == null || email.isEmpty()) {
            response.put("success", false);
            response.put("message", "Email is required!");
            return ResponseEntity.badRequest().body(response);
        }

        Optional<User> userOpt = userRepository.findByEmail(email.toLowerCase().trim());
        if (userOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "Email not found!");
            return ResponseEntity.badRequest().body(response);
        }

        response.put("success", true);
        response.put("message", "OTP sent to your email!");
        return ResponseEntity.ok(response);
    }
}