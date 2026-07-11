package com.pokedex.core.service.impl;

import com.pokedex.core.exception.DuplicateResourceException;
import com.pokedex.core.exception.ResourceNotFoundException;
import com.pokedex.core.model.Pokemon;
import com.pokedex.core.port.FavoritePersistencePort;
import com.pokedex.core.port.PokemonPersistencePort;
import com.pokedex.core.service.interfaces.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoritePersistencePort favoritePort;
    private final PokemonPersistencePort pokemonPort;

    @Override
    public List<Pokemon> findByUser(Long userId) {
        return favoritePort.findByUser(userId);
    }

    @Override
    @Transactional
    public void add(Long userId, Long pokemonId) {
        pokemonPort.findById(pokemonId)
                .orElseThrow(() -> new ResourceNotFoundException("Pokemon", "id", pokemonId));

        if (favoritePort.exists(userId, pokemonId)) {
            throw new DuplicateResourceException("Favorite", "pokemonId", pokemonId);
        }
        favoritePort.add(userId, pokemonId);
    }

    @Override
    @Transactional
    public void remove(Long userId, Long pokemonId) {
        if (!favoritePort.exists(userId, pokemonId)) {
            throw new ResourceNotFoundException("Favorite", "pokemonId", pokemonId);
        }
        favoritePort.remove(userId, pokemonId);
    }
}
