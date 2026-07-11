package com.pokedex.controller.impl;

import com.pokedex.controller.api.StatsApi;
import com.pokedex.controller.dto.response.StatsResponse;
import com.pokedex.core.model.PokemonStatsSummary;
import com.pokedex.core.service.interfaces.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class StatsController implements StatsApi {

    private final StatsService statsService;

    @Override
    public ResponseEntity<List<StatsResponse>> mostViewed(int limit) {
        return ResponseEntity.ok(toResponseList(statsService.topViewed(limit)));
    }

    @Override
    public ResponseEntity<List<StatsResponse>> mostPicked(int limit) {
        return ResponseEntity.ok(toResponseList(statsService.topPicked(limit)));
    }

    private List<StatsResponse> toResponseList(List<PokemonStatsSummary> summaries) {
        return summaries.stream()
                .map(s -> new StatsResponse(s.getPokemonId(), s.getPokemonName(), s.getViewCount(), s.getTimesPicked()))
                .toList();
    }
}
