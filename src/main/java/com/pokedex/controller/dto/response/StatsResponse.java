package com.pokedex.controller.dto.response;

public record StatsResponse(
        Long pokemonId,
        String pokemonName,
        Long viewCount,
        Long timesPicked
) {}
