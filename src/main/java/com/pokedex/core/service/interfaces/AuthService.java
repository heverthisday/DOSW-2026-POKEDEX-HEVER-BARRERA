package com.pokedex.core.service.interfaces;

public interface AuthService {

    String register(String email, String username, String rawPassword);

    String login(String email, String rawPassword);
}
