package com.leomolin.taskmanager.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Payload for authenticating an existing user.
 */
public record LoginRequest(

        @Schema(example = "leonardo@example.com")
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email,

        @Schema(example = "s3cur3-p4ss")
        @NotBlank(message = "Password is required")
        String password
) {
}
