package com.pokedex.core.service.impl;

import com.pokedex.core.model.PokemonStatsSummary;
import com.pokedex.core.port.StatsPersistencePort;
import com.pokedex.core.service.interfaces.StatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class StatsServiceImpl implements StatsService {

    private final StatsPersistencePort statsPort;

    @Override
    public void recordView(Long pokemonId, String pokemonName) {
        // Las estadisticas son "best effort": si Mongo falla, no debe tumbar
        // la consulta principal del Pokemon (que vive en Postgres).
        try {
            statsPort.recordView(pokemonId, pokemonName);
        } catch (Exception e) {
            log.warn("No se pudo registrar la vista de Pokemon {}: {}", pokemonId, e.getMessage());
        }
    }

    @Override
    public void recordPick(Long pokemonId, String pokemonName, Long teamId) {
        try {
            statsPort.recordPick(pokemonId, pokemonName, teamId);
        } catch (Exception e) {
            log.warn("No se pudo registrar la eleccion de Pokemon {}: {}", pokemonId, e.getMessage());
        }
    }

    @Override
    public List<PokemonStatsSummary> topViewed(int limit) {
        return statsPort.findTopViewed(limit);
    }

    @Override
    public List<PokemonStatsSummary> topPicked(int limit) {
        return statsPort.findTopPicked(limit);
    }
}
