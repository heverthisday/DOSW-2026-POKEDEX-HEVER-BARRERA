package com.pokedex.core.model;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder(toBuilder = true)
public class Team {

    Long id;
    Long userId;
    String name;
    List<Pokemon> pokemons; // maximo 6, validado por TeamValidator
}
