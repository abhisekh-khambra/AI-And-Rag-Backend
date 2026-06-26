package com.aichat.backend.controller;

import com.aichat.backend.dto.AuthRequest;
import com.aichat.backend.dto.AuthResponse;
import com.aichat.backend.dto.UserDto;
import com.aichat.backend.dto.UserRegisterRequest;
import com.aichat.backend.service.AuthenticationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerTest {

    @Mock
    private AuthenticationService authenticationService;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void testRegisterSuccess() throws Exception {
        UserRegisterRequest request = UserRegisterRequest.builder()
                .email("newuser@example.com")
                .username("newuser")
                .password("password123")
                .firstName("Jane")
                .lastName("Doe")
                .build();

        UserDto userDto = UserDto.builder()
                .id(1L)
                .email("newuser@example.com")
                .username("newuser")
                .firstName("Jane")
                .lastName("Doe")
                .roles(Collections.singleton("USER"))
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(authenticationService.register(any(UserRegisterRequest.class))).thenReturn(userDto);

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("newuser@example.com"));
    }

    @Test
    void testLoginSuccess() throws Exception {
        AuthRequest request = AuthRequest.builder()
                .email("user@example.com")
                .password("password123")
                .build();

        UserDto userDto = UserDto.builder()
                .id(1L)
                .email("user@example.com")
                .username("testuser")
                .roles(Collections.singleton("USER"))
                .active(true)
                .build();

        AuthResponse authResponse = AuthResponse.builder()
                .accessToken("jwt-token-here")
                .tokenType("Bearer")
                .expiresIn(86400000L)
                .user(userDto)
                .build();

        when(authenticationService.login(any(AuthRequest.class))).thenReturn(authResponse);

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.access_token").value("jwt-token-here"));
    }
}
