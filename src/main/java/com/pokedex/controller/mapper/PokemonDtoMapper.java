package com.pokedex.controller.mapper;

import com.pokedex.controller.dto.request.PokemonRequest;
import com.pokedex.controller.dto.response.PokemonResponse;
import com.pokedex.controller.dto.response.PokemonStatsResponse;
import com.pokedex.core.model.Pokemon;
import com.pokedex.core.model.PokemonStats;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PokemonDtoMapper {

    PokemonResponse toResponse(Pokemon pokemon);

    // MapStruct usa este método automáticamente para mapear Pokemon.stats -> PokemonResponse.stats
    // (misma firma de tipos). Aquí "stats" sí está en el scope del método.
    @Mapping(target = "total", expression = "java(stats.getTotal())")
    PokemonStatsResponse toStatsResponse(PokemonStats stats);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hasMega", constant = "false")
    @Mapping(target = "region", ignore = true) // el nombre se resuelve solo en lectura
    Pokemon toDomain(PokemonRequest request);

    PokemonStats toDomain(PokemonRequest.PokemonStatsRequest statsRequest);

    List<PokemonResponse> toResponseList(List<Pokemon> pokemons);
}
