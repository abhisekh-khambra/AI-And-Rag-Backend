package com.aichat.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "User DTO")
public class UserDto {

    @Schema(description = "User ID")
    private Long id;

    @Schema(description = "Email", example = "user@example.com")
    private String email;

    @Schema(description = "Username", example = "johndoe")
    private String username;

    @Schema(description = "First name", example = "John")
    private String firstName;

    @Schema(description = "Last name", example = "Doe")
    private String lastName;

    @Schema(description = "User bio")
    private String bio;

    @Schema(description = "User roles")
    private Set<String> roles;

    @Schema(description = "Account active status")
    private Boolean active;

    @Schema(description = "Account creation date")
    private LocalDateTime createdAt;

    @Schema(description = "Last update date")
    private LocalDateTime updatedAt;
}
