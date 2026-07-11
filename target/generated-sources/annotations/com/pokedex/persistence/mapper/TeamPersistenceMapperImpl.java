package com.pokedex.persistence.mapper;

import com.pokedex.core.model.Pokemon;
import com.pokedex.core.model.Team;
import com.pokedex.persistence.entity.relational.PokemonEntity;
import com.pokedex.persistence.entity.relational.TeamEntity;
import com.pokedex.persistence.entity.relational.UserEntity;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-10T19:41:09-0500",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class TeamPersistenceMapperImpl implements TeamPersistenceMapper {

    @Autowired
    private PokemonPersistenceMapper pokemonPersistenceMapper;

    @Override
    public Team toDomain(TeamEntity entity) {
        if ( entity == null ) {
            return null;
        }

        Team.TeamBuilder team = Team.builder();

        team.userId( entityUserId( entity ) );
        team.id( entity.getId() );
        team.name( entity.getName() );
        team.pokemons( pokemonEntityListToPokemonList( entity.getPokemons() ) );

        return team.build();
    }

    @Override
    public TeamEntity toEntity(Team team) {
        if ( team == null ) {
            return null;
        }

        TeamEntity.TeamEntityBuilder teamEntity = TeamEntity.builder();

        teamEntity.id( team.getId() );
        teamEntity.name( team.getName() );

        return teamEntity.build();
    }

    private Long entityUserId(TeamEntity teamEntity) {
        if ( teamEntity == null ) {
            return null;
        }
        UserEntity user = teamEntity.getUser();
        if ( user == null ) {
            return null;
        }
        Long id = user.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    protected List<Pokemon> pokemonEntityListToPokemonList(List<PokemonEntity> list) {
        if ( list == null ) {
            return null;
        }

        List<Pokemon> list1 = new ArrayList<Pokemon>( list.size() );
        for ( PokemonEntity pokemonEntity : list ) {
            list1.add( pokemonPersistenceMapper.toDomain( pokemonEntity ) );
        }

        return list1;
    }
}
