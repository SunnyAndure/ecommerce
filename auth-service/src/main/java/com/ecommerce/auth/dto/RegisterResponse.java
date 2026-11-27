package com.ecommerce.auth.dto;

public record RegisterResponse(
        Long id,
        String email,
        String role,
        String message
) {
}