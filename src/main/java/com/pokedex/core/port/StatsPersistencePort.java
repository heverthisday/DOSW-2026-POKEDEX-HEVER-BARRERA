package com.pokedex.core.port;

import com.pokedex.core.model.PokemonStatsSummary;

import java.util.List;

public interface StatsPersistencePort {

    void recordView(Long pokemonId, String pokemonName);

    void recordPick(Long pokemonId, String pokemonName, Long teamId);

    List<PokemonStatsSummary> findTopViewed(int limit);

    List<PokemonStatsSummary> findTopPicked(int limit);
}
