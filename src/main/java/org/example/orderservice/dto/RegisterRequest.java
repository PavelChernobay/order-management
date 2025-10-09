package org.example.orderservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "Username must not be null")
        @Size(min = 3, max = 10, message = "Username must be between 3 and 10 characters")
        String username,

        @NotBlank(message = "Password must not be null")
        @Size(min = 3, max = 20, message = "Password must be between 3 and 20 characters")
        String password,

        String repeatPassword
) {
}
