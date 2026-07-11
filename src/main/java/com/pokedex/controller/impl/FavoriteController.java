package com.pokedex.controller.impl;

import com.pokedex.controller.api.FavoriteApi;
import com.pokedex.controller.dto.response.PokemonResponse;
import com.pokedex.controller.mapper.PokemonDtoMapper;
import com.pokedex.core.service.interfaces.FavoriteService;
import com.pokedex.security.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class FavoriteController implements FavoriteApi {

    private final FavoriteService favoriteService;
    private final PokemonDtoMapper pokemonMapper;
    private final CurrentUserProvider currentUserProvider;

    @Override
    public ResponseEntity<List<PokemonResponse>> findMyFavorites() {
        Long userId = currentUserProvider.getCurrentUserId();
        List<PokemonResponse> favorites = pokemonMapper.toResponseList(favoriteService.findByUser(userId));
        return ResponseEntity.ok(favorites);
    }

    @Override
    public ResponseEntity<Void> add(Long pokemonId) {
        favoriteService.add(currentUserProvider.getCurrentUserId(), pokemonId);
        return ResponseEntity.status(201).build();
    }

    @Override
    public ResponseEntity<Void> remove(Long pokemonId) {
        favoriteService.remove(currentUserProvider.getCurrentUserId(), pokemonId);
        return ResponseEntity.noContent().build();
    }
}
