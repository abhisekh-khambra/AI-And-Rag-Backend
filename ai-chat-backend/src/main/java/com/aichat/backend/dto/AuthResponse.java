package com.aichat.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Authentication Response DTO")
public class AuthResponse {

    @JsonProperty("access_token")
    @Schema(description = "JWT Access Token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String accessToken;

    @JsonProperty("token_type")
    @Schema(description = "Token Type", example = "Bearer")
    private String tokenType;

    @JsonProperty("expires_in")
    @Schema(description = "Token expiration time in milliseconds")
    private Long expiresIn;

    @JsonProperty("user")
    @Schema(description = "User details")
    private UserDto user;
}
