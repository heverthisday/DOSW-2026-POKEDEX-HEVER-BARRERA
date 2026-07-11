package com.pokedex.core.port;

import com.pokedex.core.model.Pokemon;

import java.util.List;

public interface FavoritePersistencePort {

    List<Pokemon> findByUser(Long userId);

    boolean exists(Long userId, Long pokemonId);

    void add(Long userId, Long pokemonId);

    void remove(Long userId, Long pokemonId);
}
