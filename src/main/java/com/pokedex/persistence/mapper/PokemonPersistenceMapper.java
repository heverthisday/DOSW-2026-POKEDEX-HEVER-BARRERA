package com.pokedex.persistence.mapper;

import com.pokedex.core.model.Pokemon;
import com.pokedex.persistence.entity.relational.PokemonEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PokemonPersistenceMapper {

    @Mapping(source = "region.name", target = "region")
    @Mapping(source = "region.id", target = "regionId")
    @Mapping(expression = "java(entity.getTypes().stream().map(t -> t.getName()).toList())", target = "types")
    Pokemon toDomain(PokemonEntity entity);

    // region y types se resuelven explicitamente en el adapter (requieren lookup)
    @Mapping(target = "region", ignore = true)
    @Mapping(target = "types", ignore = true)
    @Mapping(target = "stats", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    PokemonEntity toEntity(Pokemon pokemon);
}
