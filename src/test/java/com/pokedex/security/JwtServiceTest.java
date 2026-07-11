package com.pokedex.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        // Secreto de prueba en Base64 (256 bits), solo para este test.
        ReflectionTestUtils.setField(jwtService, "secret",
                "dGVzdC1zZWNyZXQta2V5LWZvci1qdW5pdC10ZXN0cy1vbmx5LTEyMzQ1Ng==");
        ReflectionTestUtils.setField(jwtService, "expirationMs", 3600000L);
    }

    private UserDetails trainer() {
        return User.builder()
                .username("ash@pokedex.com")
                .password("hashed")
                .authorities(new SimpleGrantedAuthority("ROLE_TRAINER"))
                .build();
    }

    @Test
    @DisplayName("generateToken + extractUsername: el subject coincide con el username")
    void generateAndExtractUsername_roundTrip() {
        String token = jwtService.generateToken(trainer());

        String username = jwtService.extractUsername(token);

        assertThat(username).isEqualTo("ash@pokedex.com");
    }

    @Test
    @DisplayName("isTokenValid: retorna true para un token recien generado del mismo usuario")
    void isTokenValid_freshToken_true() {
        UserDetails user = trainer();
        String token = jwtService.generateToken(user);

        assertThat(jwtService.isTokenValid(token, user)).isTrue();
    }

    @Test
    @DisplayName("isTokenValid: retorna false si el username no coincide")
    void isTokenValid_differentUser_false() {
        String token = jwtService.generateToken(trainer());
        UserDetails other = User.builder()
                .username("misty@pokedex.com").password("x")
                .authorities(new SimpleGrantedAuthority("ROLE_TRAINER")).build();

        assertThat(jwtService.isTokenValid(token, other)).isFalse();
    }
}
