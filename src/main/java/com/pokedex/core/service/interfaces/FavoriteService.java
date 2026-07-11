package com.pokedex.core.service.interfaces;

import com.pokedex.core.model.Pokemon;

import java.util.List;

public interface FavoriteService {

    List<Pokemon> findByUser(Long userId);

    void add(Long userId, Long pokemonId);

    void remove(Long userId, Long pokemonId);
}
