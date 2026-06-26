package com.aichat.backend.service;

import com.aichat.backend.dto.AuthRequest;
import com.aichat.backend.dto.AuthResponse;
import com.aichat.backend.dto.UserDto;
import com.aichat.backend.dto.UserRegisterRequest;
import com.aichat.backend.security.JwtTokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AuthenticationService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private UserService userService;

    public UserDto register(UserRegisterRequest request) {
        log.info("Processing user registration for email: {}", request.getEmail());
        return userService.registerUser(request);
    }

    public AuthResponse login(AuthRequest request) {
        log.info("Processing login for email: {}", request.getEmail());

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            String jwt = tokenProvider.generateToken(authentication);
            UserDto user = userService.getUserByEmail(request.getEmail());

            return AuthResponse.builder()
                    .accessToken(jwt)
                    .tokenType("Bearer")
                    .expiresIn(tokenProvider.getExpirationTime())
                    .user(user)
                    .build();

        } catch (Exception e) {
            log.error("Authentication failed for email: {}", request.getEmail());
            throw new RuntimeException("Invalid email or password");
        }
    }
}
