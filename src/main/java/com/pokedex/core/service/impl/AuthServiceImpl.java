package com.pokedex.core.service.impl;

import com.pokedex.core.exception.BusinessException;
import com.pokedex.core.exception.DuplicateResourceException;
import com.pokedex.core.model.Role;
import com.pokedex.core.model.User;
import com.pokedex.core.port.UserPersistencePort;
import com.pokedex.core.service.interfaces.AuthService;
import com.pokedex.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserPersistencePort userPort;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public String register(String email, String username, String rawPassword) {
        if (userPort.existsByEmail(email)) {
            throw new DuplicateResourceException("User", "email", email);
        }
        User user = User.builder()
                .email(email)
                .username(username)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .role(Role.TRAINER)
                .enabled(true)
                .build();
        User saved = userPort.save(user);
        return jwtService.generateToken(toUserDetails(saved));
    }

    @Override
    public String login(String email, String rawPassword) {
        User user = userPort.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Credenciales invalidas", "INVALID_CREDENTIALS"));

        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new BusinessException("Credenciales invalidas", "INVALID_CREDENTIALS");
        }
        return jwtService.generateToken(toUserDetails(user));
    }

    private UserDetails toUserDetails(User user) {
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPasswordHash())
                .authorities(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
                .disabled(!user.isEnabled())
                .build();
    }
}
