package com.ecommerce.auth.dto;

public record LoginResponse(

        Long id,
        String email,
        String role,
        String accessToken,
        String tokenType,
        long expiresIn,
        String message

) {
}