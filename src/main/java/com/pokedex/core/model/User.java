package com.pokedex.core.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder(toBuilder = true)
public class User {

    Long id;
    String email;
    String username;
    String passwordHash;
    Role role;
    boolean enabled;
}
