package com.pokedex.core.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PokemonStatsSummary {
    Long pokemonId;
    String pokemonName;
    Long viewCount;
    Long timesPicked;
}
