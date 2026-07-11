package com.pokedex.security;

import com.pokedex.core.exception.ResourceNotFoundException;
import com.pokedex.core.model.Role;
import com.pokedex.core.model.User;
import com.pokedex.core.port.UserPersistencePort;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CurrentUserProviderTest {

    @Mock
    private UserPersistencePort userPort;

    @InjectMocks
    private CurrentUserProvider provider;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(String email) {
        var auth = new UsernamePasswordAuthenticationToken(email, null);
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    @DisplayName("getCurrentUser: resuelve el usuario a partir del email autenticado")
    void getCurrentUser_returnsUser() {
        authenticateAs("ash@pokedex.com");
        User user = User.builder().id(1L).email("ash@pokedex.com").role(Role.TRAINER).build();
        when(userPort.findByEmail("ash@pokedex.com")).thenReturn(Optional.of(user));

        User result = provider.getCurrentUser();

        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("getCurrentUser: lanza ResourceNotFoundException si el usuario del token no existe")
    void getCurrentUser_userNotFound_throws() {
        authenticateAs("fantasma@pokedex.com");
        when(userPort.findByEmail("fantasma@pokedex.com")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> provider.getCurrentUser());
    }

    @Test
    @DisplayName("getCurrentUserId: retorna el id del usuario autenticado")
    void getCurrentUserId_returnsId() {
        authenticateAs("ash@pokedex.com");
        User user = User.builder().id(42L).email("ash@pokedex.com").role(Role.TRAINER).build();
        when(userPort.findByEmail("ash@pokedex.com")).thenReturn(Optional.of(user));

        Long id = provider.getCurrentUserId();

        assertThat(id).isEqualTo(42L);
    }
}
