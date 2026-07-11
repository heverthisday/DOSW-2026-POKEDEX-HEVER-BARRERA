package com.pokedex.security;

import com.pokedex.core.exception.ResourceNotFoundException;
import com.pokedex.core.model.User;
import com.pokedex.core.port.UserPersistencePort;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Resuelve el usuario de negocio (core/model/User) autenticado actualmente,
 * a partir del email guardado como "subject" del JWT.
 */
@Component
@RequiredArgsConstructor
public class CurrentUserProvider {

    private final UserPersistencePort userPort;

    public User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userPort.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }
}
