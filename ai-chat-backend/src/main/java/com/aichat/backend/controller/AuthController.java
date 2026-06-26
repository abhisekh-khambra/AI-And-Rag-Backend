package com.aichat.backend.controller;

import com.aichat.backend.dto.*;
import com.aichat.backend.service.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "User authentication and registration endpoints")
@Slf4j
public class AuthController {

    @Autowired
    private AuthenticationService authenticationService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<ApiResponse<UserDto>> register(
            @Valid @RequestBody UserRegisterRequest request) {

        log.info("Register endpoint called for email: {}", request.getEmail());

        UserDto user = authenticationService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(user, "User registered successfully", HttpStatus.CREATED.value()));
    }

    @PostMapping("/login")
    @Operation(summary = "User login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody AuthRequest request) {

        log.info("Login endpoint called for email: {}", request.getEmail());

        AuthResponse authResponse = authenticationService.login(request);

        return ResponseEntity.ok(
                ApiResponse.success(authResponse, "Login successful")
        );
    }

    @GetMapping("/test")
    public String test() {
        return "Auth Controller Working";
    }
}
