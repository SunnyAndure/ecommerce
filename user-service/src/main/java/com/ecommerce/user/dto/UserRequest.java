package com.ecommerce.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name cannot exceed 100 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Please provide a valid email")
        @Size(max = 150, message = "Email cannot exceed 150 characters")
        String email,

        @Pattern(
                regexp = "^[0-9]{10,15}$",
                message = "Phone must contain 10 to 15 digits"
        )
        String phone

) {
}