package com.pokedex.controller.impl;

import com.pokedex.controller.dto.request.LoginRequest;
import com.pokedex.controller.dto.request.RegisterRequest;
import com.pokedex.controller.dto.response.TokenResponse;
import com.pokedex.core.service.interfaces.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController controller;

    @Test
    @DisplayName("register: retorna el token generado")
    void register_returnsToken() {
        RegisterRequest request = new RegisterRequest("ash@pokedex.com", "ash", "pikachu123");
        when(authService.register("ash@pokedex.com", "ash", "pikachu123")).thenReturn("jwt-token");

        ResponseEntity<TokenResponse> result = controller.register(request);

        assertThat(result.getBody().token()).isEqualTo("jwt-token");
        assertThat(result.getBody().tokenType()).isEqualTo("Bearer");
    }

    @Test
    @DisplayName("login: retorna el token generado")
    void login_returnsToken() {
        LoginRequest request = new LoginRequest("ash@pokedex.com", "pikachu123");
        when(authService.login("ash@pokedex.com", "pikachu123")).thenReturn("jwt-token");

        ResponseEntity<TokenResponse> result = controller.login(request);

        assertThat(result.getBody().token()).isEqualTo("jwt-token");
    }
}
