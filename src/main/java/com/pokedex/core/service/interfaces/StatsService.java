package com.pokedex.core.service.interfaces;

import com.pokedex.core.model.PokemonStatsSummary;

import java.util.List;

public interface StatsService {

    void recordView(Long pokemonId, String pokemonName);

    void recordPick(Long pokemonId, String pokemonName, Long teamId);

    List<PokemonStatsSummary> topViewed(int limit);

    List<PokemonStatsSummary> topPicked(int limit);
}
