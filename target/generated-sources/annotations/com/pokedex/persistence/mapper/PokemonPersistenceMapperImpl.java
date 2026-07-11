package com.pokedex.persistence.mapper;

import com.pokedex.core.model.Pokemon;
import com.pokedex.core.model.PokemonStats;
import com.pokedex.persistence.entity.relational.PokemonEntity;
import com.pokedex.persistence.entity.relational.PokemonStatsEntity;
import com.pokedex.persistence.entity.relational.RegionEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-10T21:14:40-0500",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class PokemonPersistenceMapperImpl implements PokemonPersistenceMapper {

    @Override
    public Pokemon toDomain(PokemonEntity entity) {
        if ( entity == null ) {
            return null;
        }

        Pokemon.PokemonBuilder pokemon = Pokemon.builder();

        pokemon.region( entityRegionName( entity ) );
        pokemon.regionId( entityRegionId( entity ) );
        pokemon.id( entity.getId() );
        pokemon.nationalNumber( entity.getNationalNumber() );
        pokemon.name( entity.getName() );
        pokemon.description( entity.getDescription() );
        pokemon.imageUrl( entity.getImageUrl() );
        pokemon.generation( entity.getGeneration() );
        pokemon.hasMega( entity.getHasMega() );
        pokemon.stats( pokemonStatsEntityToPokemonStats( entity.getStats() ) );

        pokemon.types( entity.getTypes().stream().map(t -> t.getName()).toList() );

        return pokemon.build();
    }

    @Override
    public PokemonEntity toEntity(Pokemon pokemon) {
        if ( pokemon == null ) {
            return null;
        }

        PokemonEntity.PokemonEntityBuilder pokemonEntity = PokemonEntity.builder();

        pokemonEntity.id( pokemon.getId() );
        pokemonEntity.nationalNumber( pokemon.getNationalNumber() );
        pokemonEntity.name( pokemon.getName() );
        pokemonEntity.description( pokemon.getDescription() );
        pokemonEntity.imageUrl( pokemon.getImageUrl() );
        pokemonEntity.generation( pokemon.getGeneration() );
        pokemonEntity.hasMega( pokemon.getHasMega() );

        return pokemonEntity.build();
    }

    private String entityRegionName(PokemonEntity pokemonEntity) {
        if ( pokemonEntity == null ) {
            return null;
        }
        RegionEntity region = pokemonEntity.getRegion();
        if ( region == null ) {
            return null;
        }
        String name = region.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }

    private Long entityRegionId(PokemonEntity pokemonEntity) {
        if ( pokemonEntity == null ) {
            return null;
        }
        RegionEntity region = pokemonEntity.getRegion();
        if ( region == null ) {
            return null;
        }
        Long id = region.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    protected PokemonStats pokemonStatsEntityToPokemonStats(PokemonStatsEntity pokemonStatsEntity) {
        if ( pokemonStatsEntity == null ) {
            return null;
        }

        PokemonStats.PokemonStatsBuilder pokemonStats = PokemonStats.builder();

        pokemonStats.hp( pokemonStatsEntity.getHp() );
        pokemonStats.attack( pokemonStatsEntity.getAttack() );
        pokemonStats.defense( pokemonStatsEntity.getDefense() );
        pokemonStats.specialAttack( pokemonStatsEntity.getSpecialAttack() );
        pokemonStats.specialDefense( pokemonStatsEntity.getSpecialDefense() );
        pokemonStats.speed( pokemonStatsEntity.getSpeed() );

        return pokemonStats.build();
    }
}
