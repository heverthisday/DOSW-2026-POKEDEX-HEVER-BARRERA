package com.pokedex.controller.mapper;

import com.pokedex.controller.dto.request.TeamRequest;
import com.pokedex.controller.dto.response.PokemonResponse;
import com.pokedex.controller.dto.response.TeamResponse;
import com.pokedex.core.model.Team;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-10T21:14:40-0500",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class TeamDtoMapperImpl implements TeamDtoMapper {

    @Autowired
    private PokemonDtoMapper pokemonDtoMapper;

    @Override
    public TeamResponse toResponse(Team team) {
        if ( team == null ) {
            return null;
        }

        Long id = null;
        String name = null;
        List<PokemonResponse> pokemons = null;

        id = team.getId();
        name = team.getName();
        pokemons = pokemonDtoMapper.toResponseList( team.getPokemons() );

        TeamResponse teamResponse = new TeamResponse( id, name, pokemons );

        return teamResponse;
    }

    @Override
    public List<TeamResponse> toResponseList(List<Team> teams) {
        if ( teams == null ) {
            return null;
        }

        List<TeamResponse> list = new ArrayList<TeamResponse>( teams.size() );
        for ( Team team : teams ) {
            list.add( toResponse( team ) );
        }

        return list;
    }

    @Override
    public Team toDomain(TeamRequest request) {
        if ( request == null ) {
            return null;
        }

        Team.TeamBuilder team = Team.builder();

        team.pokemons( idsToPokemons( request.pokemonIds() ) );
        team.name( request.name() );

        return team.build();
    }
}
