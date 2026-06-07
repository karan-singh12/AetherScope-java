package com.observability.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SignupRequest {
    private String name;

    @NotBlank(message = "Invalid email address")
    @Email(message = "Invalid email address")
    private String email;

    @NotBlank(message = "Password must contain at least 6 characters")
    @Size(min = 6, message = "Password must contain at least 6 characters")
    private String password;
}
