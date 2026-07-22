package com.leomolin.taskmanager.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response returned after a successful register or login, carrying the JWT.
 */
public record AuthResponse(

        @Schema(description = "JWT access token to be sent as 'Authorization: Bearer <token>'")
        String token,

        @Schema(example = "Bearer")
        String tokenType,

        @Schema(description = "Token lifetime in seconds", example = "86400")
        long expiresInSeconds,

        @Schema(example = "leonardo@example.com")
        String email,

        @Schema(example = "Leonardo Molin de Andrade")
        String name
) {
    public static AuthResponse of(String token, long expiresInSeconds, String email, String name) {
        return new AuthResponse(token, "Bearer", expiresInSeconds, email, name);
    }
}
