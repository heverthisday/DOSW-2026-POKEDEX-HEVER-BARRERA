package com.pokedex.persistence.mapper;

import com.pokedex.core.model.Team;
import com.pokedex.persistence.entity.relational.TeamEntity;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = PokemonPersistenceMapper.class)
public interface TeamPersistenceMapper {

    @Mapping(source = "user.id", target = "userId")
    Team toDomain(TeamEntity entity);

    @Mapping(target = "user", ignore = true)   // se resuelve en el adapter (referencia proxy)
    @Mapping(target = "pokemons", ignore = true) // se resuelve en el adapter (referencias proxy)
    TeamEntity toEntity(Team team);
}
