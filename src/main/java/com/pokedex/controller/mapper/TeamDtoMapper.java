package com.pokedex.controller.mapper;

import com.pokedex.controller.dto.request.TeamRequest;
import com.pokedex.controller.dto.response.TeamResponse;
import com.pokedex.core.model.Pokemon;
import com.pokedex.core.model.Team;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = PokemonDtoMapper.class)
public interface TeamDtoMapper {

    TeamResponse toResponse(Team team);

    List<TeamResponse> toResponseList(List<Team> teams);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true) // se asigna en el controller/service con el usuario autenticado
    @Mapping(target = "pokemons", source = "pokemonIds", qualifiedByName = "idsToPokemons")
    Team toDomain(TeamRequest request);

    @org.mapstruct.Named("idsToPokemons")
    default List<Pokemon> idsToPokemons(List<Long> pokemonIds) {
        // Solo el id importa aca: el adapter de persistencia resuelve la referencia real.
        return pokemonIds.stream().map(id -> Pokemon.builder().id(id).build()).toList();
    }
}
