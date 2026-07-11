package com.pokedex.core.service;

import com.pokedex.core.exception.BusinessException;
import com.pokedex.core.exception.DuplicateResourceException;
import com.pokedex.core.model.Role;
import com.pokedex.core.model.User;
import com.pokedex.core.port.UserPersistencePort;
import com.pokedex.core.service.impl.AuthServiceImpl;
import com.pokedex.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserPersistencePort userPort;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthServiceImpl service;

    private User savedUser;

    @BeforeEach
    void setUp() {
        savedUser = User.builder()
                .id(1L).email("ash@pokedex.com").username("ash")
                .passwordHash("hashed").role(Role.TRAINER).enabled(true)
                .build();
    }

    @Test
    @DisplayName("register: crea el usuario, lo hashea y retorna un JWT")
    void register_valid_returnsToken() {
        when(userPort.existsByEmail("ash@pokedex.com")).thenReturn(false);
        when(passwordEncoder.encode("pikachu123")).thenReturn("hashed");
        when(userPort.save(any(User.class))).thenReturn(savedUser);
        when(jwtService.generateToken(any())).thenReturn("jwt-token");

        String token = service.register("ash@pokedex.com", "ash", "pikachu123");

        assertThat(token).isEqualTo("jwt-token");
        verify(userPort).save(any(User.class));
    }

    @Test
    @DisplayName("register: lanza DuplicateResourceException si el email ya existe")
    void register_duplicateEmail_throws() {
        when(userPort.existsByEmail("ash@pokedex.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> service.register("ash@pokedex.com", "ash", "pikachu123"));
        verify(userPort, never()).save(any());
    }

    @Test
    @DisplayName("login: retorna un JWT cuando las credenciales son correctas")
    void login_validCredentials_returnsToken() {
        when(userPort.findByEmail("ash@pokedex.com")).thenReturn(Optional.of(savedUser));
        when(passwordEncoder.matches("pikachu123", "hashed")).thenReturn(true);
        when(jwtService.generateToken(any())).thenReturn("jwt-token");

        String token = service.login("ash@pokedex.com", "pikachu123");

        assertThat(token).isEqualTo("jwt-token");
    }

    @Test
    @DisplayName("login: lanza BusinessException si el usuario no existe")
    void login_userNotFound_throws() {
        when(userPort.findByEmail("noexiste@pokedex.com")).thenReturn(Optional.empty());

        assertThrows(BusinessException.class,
                () -> service.login("noexiste@pokedex.com", "cualquiera"));
    }

    @Test
    @DisplayName("login: lanza BusinessException si el password no coincide")
    void login_wrongPassword_throws() {
        when(userPort.findByEmail("ash@pokedex.com")).thenReturn(Optional.of(savedUser));
        when(passwordEncoder.matches("incorrecto", "hashed")).thenReturn(false);

        assertThrows(BusinessException.class,
                () -> service.login("ash@pokedex.com", "incorrecto"));
    }
}
