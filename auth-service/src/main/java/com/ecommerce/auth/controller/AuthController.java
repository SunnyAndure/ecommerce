
package com.ecommerce.auth.controller;

import com.ecommerce.auth.dto.RegisterRequest;
import com.ecommerce.auth.dto.RegisterResponse;
import com.ecommerce.auth.dto.LoginRequest;
import com.ecommerce.auth.dto.LoginResponse;
import com.ecommerce.auth.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // 1. User Registration

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.register(request));
    }

    // 2. User Login and JWT Generation

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
                authService.login(request)
        );
    }

    // 3. Get Current Authenticated User

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser(
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(
                Map.of(
                        "id", jwt.getSubject(),
                        "email", jwt.getClaimAsString("email"),
                        "roles", jwt.getClaimAsStringList("roles")
                )
        );
    }

    // 4. User Dashboard

    @GetMapping("/user/dashboard")
    public ResponseEntity<String> userDashboard() {

        return ResponseEntity.ok(
                "Welcome to User Dashboard"
        );
    }

    // 5. Admin Dashboard

    @GetMapping("/admin/dashboard")
    public ResponseEntity<String> adminDashboard() {

        return ResponseEntity.ok(
                "Welcome to Admin Dashboard"
        );
    }

    // 6. Method-Level Authorization

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/reports")
    public ResponseEntity<String> getReports() {

        return ResponseEntity.ok(
                "Admin reports accessed successfully"
        );
    }
}
