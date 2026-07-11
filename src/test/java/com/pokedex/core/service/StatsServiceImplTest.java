package com.pokedex.core.service;

import com.pokedex.core.model.PokemonStatsSummary;
import com.pokedex.core.port.StatsPersistencePort;
import com.pokedex.core.service.impl.StatsServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatsServiceImplTest {

    @Mock
    private StatsPersistencePort statsPort;

    @InjectMocks
    private StatsServiceImpl service;

    @Test
    @DisplayName("recordView: delega al puerto de persistencia")
    void recordView_delegatesToPort() {
        service.recordView(1L, "Pikachu");

        verify(statsPort).recordView(1L, "Pikachu");
    }

    @Test
    @DisplayName("recordView: no propaga la excepcion si Mongo falla (best-effort)")
    void recordView_whenPortThrows_doesNotPropagate() {
        doThrow(new RuntimeException("Mongo caido")).when(statsPort).recordView(1L, "Pikachu");

        // no debe lanzar excepcion
        service.recordView(1L, "Pikachu");

        verify(statsPort).recordView(1L, "Pikachu");
    }

    @Test
    @DisplayName("recordPick: delega al puerto de persistencia")
    void recordPick_delegatesToPort() {
        service.recordPick(1L, "Pikachu", 100L);

        verify(statsPort).recordPick(1L, "Pikachu", 100L);
    }

    @Test
    @DisplayName("recordPick: no propaga la excepcion si Mongo falla (best-effort)")
    void recordPick_whenPortThrows_doesNotPropagate() {
        doThrow(new RuntimeException("Mongo caido")).when(statsPort).recordPick(1L, "Pikachu", 100L);

        service.recordPick(1L, "Pikachu", 100L);

        verify(statsPort).recordPick(1L, "Pikachu", 100L);
    }

    @Test
    @DisplayName("topViewed: retorna lo que entrega el puerto")
    void topViewed_returnsPortResult() {
        PokemonStatsSummary summary = PokemonStatsSummary.builder()
                .pokemonId(1L).pokemonName("Pikachu").viewCount(5L).timesPicked(0L).build();
        when(statsPort.findTopViewed(10)).thenReturn(List.of(summary));

        List<PokemonStatsSummary> result = service.topViewed(10);

        assertThat(result).containsExactly(summary);
    }

    @Test
    @DisplayName("topPicked: retorna lo que entrega el puerto")
    void topPicked_returnsPortResult() {
        PokemonStatsSummary summary = PokemonStatsSummary.builder()
                .pokemonId(1L).pokemonName("Pikachu").viewCount(0L).timesPicked(3L).build();
        when(statsPort.findTopPicked(10)).thenReturn(List.of(summary));

        List<PokemonStatsSummary> result = service.topPicked(10);

        assertThat(result).containsExactly(summary);
    }
}
