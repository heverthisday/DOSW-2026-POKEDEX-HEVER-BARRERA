package com.pokedex.persistence.adapter;

import com.pokedex.core.model.PokemonStatsSummary;
import com.pokedex.core.port.StatsPersistencePort;
import com.pokedex.persistence.entity.document.PokemonViewDocument;
import com.pokedex.persistence.entity.document.TeamStatsDocument;
import com.pokedex.persistence.repository.document.PokemonViewMongoRepository;
import com.pokedex.persistence.repository.document.TeamStatsMongoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class StatsPersistenceAdapter implements StatsPersistencePort {

    private final PokemonViewMongoRepository viewRepository;
    private final TeamStatsMongoRepository teamStatsRepository;
    private final MongoTemplate mongoTemplate;

    @Override
    public void recordView(Long pokemonId, String pokemonName) {
        PokemonViewDocument doc = viewRepository.findByPokemonId(pokemonId)
                .orElseGet(() -> PokemonViewDocument.builder()
                        .pokemonId(pokemonId)
                        .pokemonName(pokemonName)
                        .viewCount(0L)
                        .build());

        doc.setViewCount(doc.getViewCount() + 1);
        doc.setLastViewed(LocalDateTime.now());
        viewRepository.save(doc);
    }

    @Override
    public void recordPick(Long pokemonId, String pokemonName, Long teamId) {
        TeamStatsDocument doc = teamStatsRepository.findByPokemonId(pokemonId)
                .orElseGet(() -> TeamStatsDocument.builder()
                        .pokemonId(pokemonId)
                        .pokemonName(pokemonName)
                        .timesPicked(0L)
                        .pickedByTeams(new ArrayList<>())
                        .build());

        doc.setTimesPicked(doc.getTimesPicked() + 1);
        if (doc.getPickedByTeams() == null) {
            doc.setPickedByTeams(new ArrayList<>());
        }
        if (!doc.getPickedByTeams().contains(teamId)) {
            doc.getPickedByTeams().add(teamId);
        }
        teamStatsRepository.save(doc);
    }

    @Override
    public List<PokemonStatsSummary> findTopViewed(int limit) {
        Query query = new Query().with(Sort.by(Sort.Direction.DESC, "view_count")).limit(limit);
        return mongoTemplate.find(query, PokemonViewDocument.class).stream()
                .map(d -> PokemonStatsSummary.builder()
                        .pokemonId(d.getPokemonId())
                        .pokemonName(d.getPokemonName())
                        .viewCount(d.getViewCount())
                        .timesPicked(0L)
                        .build())
                .toList();
    }

    @Override
    public List<PokemonStatsSummary> findTopPicked(int limit) {
        Query query = new Query().with(Sort.by(Sort.Direction.DESC, "times_picked")).limit(limit);
        return mongoTemplate.find(query, TeamStatsDocument.class).stream()
                .map(d -> PokemonStatsSummary.builder()
                        .pokemonId(d.getPokemonId())
                        .pokemonName(d.getPokemonName())
                        .viewCount(0L)
                        .timesPicked(d.getTimesPicked())
                        .build())
                .toList();
    }
}
