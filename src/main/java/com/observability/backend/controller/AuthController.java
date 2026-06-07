package com.observability.backend.controller;

import com.observability.backend.dto.ApiResponse;
import com.observability.backend.dto.LoginRequest;
import com.observability.backend.dto.SignupRequest;
import com.observability.backend.dto.UpdateProfileRequest;
import com.observability.backend.entity.User;
import com.observability.backend.repository.UserRepository;
import com.observability.backend.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    public AuthController(AuthService authService, UserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<Map<String, Object>>> signUp(@Valid @RequestBody SignupRequest request) throws Exception {
        Map<String, Object> data = authService.signUp(request.getName(), request.getEmail(), request.getPassword());
        return ApiResponse.success("Signup successful", data);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@Valid @RequestBody LoginRequest request) throws Exception {
        Map<String, Object> data = authService.login(request.getEmail(), request.getPassword());
        return ApiResponse.success("Login successful", data);
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProfile(HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        if (userId == null) {
            return ApiResponse.unauthorized("Unauthorized");
        }

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ApiResponse.notFound("User not found");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("name", user.getName());
        data.put("email", user.getEmail());

        return ApiResponse.success("Profile retrieved", data);
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateProfile(
            HttpServletRequest request,
            @RequestBody UpdateProfileRequest body) throws Exception {
        String userId = (String) request.getAttribute("userId");
        if (userId == null) {
            return ApiResponse.unauthorized("Unauthorized");
        }

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ApiResponse.notFound("User not found");
        }

        String email = body.getEmail();
        String name = body.getName();

        if (email != null && !email.trim().isEmpty()) {
            String normalizedEmail = email.toLowerCase().trim();
            User existing = userRepository.findByEmail(normalizedEmail).orElse(null);
            if (existing != null && !existing.getId().equals(userId)) {
                return ApiResponse.error("Email already in use", 400, null);
            }
            user.setEmail(normalizedEmail);
        }

        if (name != null) {
            user.setName(name.trim());
        }

        User updatedUser = userRepository.save(user);

        Map<String, Object> data = new HashMap<>();
        data.put("id", updatedUser.getId());
        data.put("name", updatedUser.getName());
        data.put("email", updatedUser.getEmail());

        return ApiResponse.success("Profile updated successfully", data);
    }
}
