package com.pokedex.controller.mapper;

import com.pokedex.controller.dto.request.PokemonRequest;
import com.pokedex.controller.dto.response.PokemonResponse;
import com.pokedex.controller.dto.response.PokemonStatsResponse;
import com.pokedex.core.model.Pokemon;
import com.pokedex.core.model.PokemonStats;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-10T21:14:40-0500",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class PokemonDtoMapperImpl implements PokemonDtoMapper {

    @Override
    public PokemonResponse toResponse(Pokemon pokemon) {
        if ( pokemon == null ) {
            return null;
        }

        Long id = null;
        Integer nationalNumber = null;
        String name = null;
        String description = null;
        String imageUrl = null;
        List<String> types = null;
        String region = null;
        Integer generation = null;
        Boolean hasMega = null;
        PokemonStatsResponse stats = null;

        id = pokemon.getId();
        nationalNumber = pokemon.getNationalNumber();
        name = pokemon.getName();
        description = pokemon.getDescription();
        imageUrl = pokemon.getImageUrl();
        List<String> list = pokemon.getTypes();
        if ( list != null ) {
            types = new ArrayList<String>( list );
        }
        region = pokemon.getRegion();
        generation = pokemon.getGeneration();
        hasMega = pokemon.getHasMega();
        stats = toStatsResponse( pokemon.getStats() );

        PokemonResponse pokemonResponse = new PokemonResponse( id, nationalNumber, name, description, imageUrl, types, region, generation, hasMega, stats );

        return pokemonResponse;
    }

    @Override
    public PokemonStatsResponse toStatsResponse(PokemonStats stats) {
        if ( stats == null ) {
            return null;
        }

        Integer hp = null;
        Integer attack = null;
        Integer defense = null;
        Integer specialAttack = null;
        Integer specialDefense = null;
        Integer speed = null;

        hp = stats.getHp();
        attack = stats.getAttack();
        defense = stats.getDefense();
        specialAttack = stats.getSpecialAttack();
        specialDefense = stats.getSpecialDefense();
        speed = stats.getSpeed();

        Integer total = stats.getTotal();

        PokemonStatsResponse pokemonStatsResponse = new PokemonStatsResponse( hp, attack, defense, specialAttack, specialDefense, speed, total );

        return pokemonStatsResponse;
    }

    @Override
    public Pokemon toDomain(PokemonRequest request) {
        if ( request == null ) {
            return null;
        }

        Pokemon.PokemonBuilder pokemon = Pokemon.builder();

        pokemon.nationalNumber( request.nationalNumber() );
        pokemon.name( request.name() );
        pokemon.description( request.description() );
        pokemon.imageUrl( request.imageUrl() );
        List<String> list = request.types();
        if ( list != null ) {
            pokemon.types( new ArrayList<String>( list ) );
        }
        pokemon.regionId( request.regionId() );
        pokemon.generation( request.generation() );
        pokemon.stats( toDomain( request.stats() ) );

        pokemon.hasMega( false );

        return pokemon.build();
    }

    @Override
    public PokemonStats toDomain(PokemonRequest.PokemonStatsRequest statsRequest) {
        if ( statsRequest == null ) {
            return null;
        }

        PokemonStats.PokemonStatsBuilder pokemonStats = PokemonStats.builder();

        pokemonStats.hp( statsRequest.hp() );
        pokemonStats.attack( statsRequest.attack() );
        pokemonStats.defense( statsRequest.defense() );
        pokemonStats.specialAttack( statsRequest.specialAttack() );
        pokemonStats.specialDefense( statsRequest.specialDefense() );
        pokemonStats.speed( statsRequest.speed() );

        return pokemonStats.build();
    }

    @Override
    public List<PokemonResponse> toResponseList(List<Pokemon> pokemons) {
        if ( pokemons == null ) {
            return null;
        }

        List<PokemonResponse> list = new ArrayList<PokemonResponse>( pokemons.size() );
        for ( Pokemon pokemon : pokemons ) {
            list.add( toResponse( pokemon ) );
        }

        return list;
    }
}
