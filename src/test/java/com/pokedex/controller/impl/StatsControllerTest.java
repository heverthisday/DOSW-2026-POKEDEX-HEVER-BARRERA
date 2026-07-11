package com.pokedex.controller.impl;

import com.pokedex.controller.dto.response.StatsResponse;
import com.pokedex.core.model.PokemonStatsSummary;
import com.pokedex.core.service.interfaces.StatsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatsControllerTest {

    @Mock
    private StatsService statsService;

    @InjectMocks
    private StatsController controller;

    @Test
    @DisplayName("mostViewed: mapea los resumenes a StatsResponse")
    void mostViewed_returnsMapped() {
        PokemonStatsSummary summary = PokemonStatsSummary.builder()
                .pokemonId(1L).pokemonName("Pikachu").viewCount(5L).timesPicked(0L).build();
        when(statsService.topViewed(10)).thenReturn(List.of(summary));

        ResponseEntity<List<StatsResponse>> result = controller.mostViewed(10);

        assertThat(result.getBody()).hasSize(1);
        assertThat(result.getBody().get(0).viewCount()).isEqualTo(5L);
    }

    @Test
    @DisplayName("mostPicked: mapea los resumenes a StatsResponse")
    void mostPicked_returnsMapped() {
        PokemonStatsSummary summary = PokemonStatsSummary.builder()
                .pokemonId(1L).pokemonName("Pikachu").viewCount(0L).timesPicked(3L).build();
        when(statsService.topPicked(10)).thenReturn(List.of(summary));

        ResponseEntity<List<StatsResponse>> result = controller.mostPicked(10);

        assertThat(result.getBody()).hasSize(1);
        assertThat(result.getBody().get(0).timesPicked()).isEqualTo(3L);
    }
}
