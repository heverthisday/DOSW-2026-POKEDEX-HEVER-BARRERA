package com.pokedex.controller.impl;

import com.pokedex.controller.api.AuthApi;
import com.pokedex.controller.dto.request.LoginRequest;
import com.pokedex.controller.dto.request.RegisterRequest;
import com.pokedex.controller.dto.response.TokenResponse;
import com.pokedex.core.service.interfaces.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController implements AuthApi {

    private final AuthService authService;

    @Override
    public ResponseEntity<TokenResponse> register(RegisterRequest request) {
        String token = authService.register(request.email(), request.username(), request.password());
        return ResponseEntity.ok(TokenResponse.bearer(token));
    }

    @Override
    public ResponseEntity<TokenResponse> login(LoginRequest request) {
        String token = authService.login(request.email(), request.password());
        return ResponseEntity.ok(TokenResponse.bearer(token));
    }
}
