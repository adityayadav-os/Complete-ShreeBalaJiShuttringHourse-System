package com.adi.ShreeBalaJiSettringHouseApp.controller;

import com.adi.ShreeBalaJiSettringHouseApp.dto.ApiResponse;
import com.adi.ShreeBalaJiSettringHouseApp.dto.AuthResponse;

import com.adi.ShreeBalaJiSettringHouseApp.dto.LoginRequest;
import com.adi.ShreeBalaJiSettringHouseApp.dto.RegisterRequest;
import com.adi.ShreeBalaJiSettringHouseApp.entity.UserEntity;
import com.adi.ShreeBalaJiSettringHouseApp.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    // Unified Registration. Body: { "name", "email", "password", "confirmPassword", "role": "ADMIN" | "CUSTOMER" }
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(new ApiResponse<>(true, "User registered successfully", response));
    }

    // Login with email + password. Body: { "email", "password" }. Returns JWT token.
    // Works for ADMIN, STAFF, and CUSTOMER alike.
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Login successful", response));
    }

    // Retrieve admin details
    @GetMapping("/admin")
    public ResponseEntity<ApiResponse<List<UserEntity>>> getAdmins() {
        List<UserEntity> admins = authService.getAdmins();
        return ResponseEntity.ok(new ApiResponse<>(true, "Admins retrieved successfully", admins));
    }
}
