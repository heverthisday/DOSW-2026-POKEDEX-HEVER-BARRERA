package com.pokedex.controller.api;

import com.pokedex.controller.dto.response.PokemonResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Favorites", description = "Pokemon favoritos del entrenador autenticado")
@RequestMapping("/v1/favorites")
@SecurityRequirement(name = "Bearer Authentication")
public interface FavoriteApi {

    @Operation(summary = "Ver mis favoritos")
    @GetMapping
    ResponseEntity<List<PokemonResponse>> findMyFavorites();

    @Operation(summary = "Agregar un Pokemon a favoritos")
    @PostMapping("/{pokemonId}")
    ResponseEntity<Void> add(@PathVariable Long pokemonId);

    @Operation(summary = "Quitar un Pokemon de favoritos")
    @DeleteMapping("/{pokemonId}")
    ResponseEntity<Void> remove(@PathVariable Long pokemonId);
}
