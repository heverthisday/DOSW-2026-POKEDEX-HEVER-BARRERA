package com.pokedex.persistence.adapter;

import com.pokedex.core.model.PokemonStatsSummary;
import com.pokedex.persistence.entity.document.PokemonViewDocument;
import com.pokedex.persistence.entity.document.TeamStatsDocument;
import com.pokedex.persistence.repository.document.PokemonViewMongoRepository;
import com.pokedex.persistence.repository.document.TeamStatsMongoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatsPersistenceAdapterTest {

    @Mock
    private PokemonViewMongoRepository viewRepository;
    @Mock
    private TeamStatsMongoRepository teamStatsRepository;
    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private StatsPersistenceAdapter adapter;

    @Test
    @DisplayName("recordView: crea un documento nuevo la primera vez")
    void recordView_newPokemon_createsDocument() {
        when(viewRepository.findByPokemonId(1L)).thenReturn(Optional.empty());
        ArgumentCaptor<PokemonViewDocument> captor = ArgumentCaptor.forClass(PokemonViewDocument.class);

        adapter.recordView(1L, "Pikachu");

        verify(viewRepository).save(captor.capture());
        assertThat(captor.getValue().getViewCount()).isEqualTo(1L);
    }

    @Test
    @DisplayName("recordView: incrementa el contador si ya existia")
    void recordView_existingPokemon_incrementsCount() {
        PokemonViewDocument existing = PokemonViewDocument.builder()
                .pokemonId(1L).pokemonName("Pikachu").viewCount(4L).build();
        when(viewRepository.findByPokemonId(1L)).thenReturn(Optional.of(existing));
        ArgumentCaptor<PokemonViewDocument> captor = ArgumentCaptor.forClass(PokemonViewDocument.class);

        adapter.recordView(1L, "Pikachu");

        verify(viewRepository).save(captor.capture());
        assertThat(captor.getValue().getViewCount()).isEqualTo(5L);
    }

    @Test
    @DisplayName("recordPick: crea un documento nuevo con el equipo en la lista")
    void recordPick_newPokemon_createsDocument() {
        when(teamStatsRepository.findByPokemonId(1L)).thenReturn(Optional.empty());
        ArgumentCaptor<TeamStatsDocument> captor = ArgumentCaptor.forClass(TeamStatsDocument.class);

        adapter.recordPick(1L, "Pikachu", 100L);

        verify(teamStatsRepository).save(captor.capture());
        assertThat(captor.getValue().getTimesPicked()).isEqualTo(1L);
        assertThat(captor.getValue().getPickedByTeams()).containsExactly(100L);
    }

    @Test
    @DisplayName("recordPick: no duplica el mismo equipo en la lista")
    void recordPick_sameTeamTwice_doesNotDuplicate() {
        TeamStatsDocument existing = TeamStatsDocument.builder()
                .pokemonId(1L).pokemonName("Pikachu").timesPicked(1L)
                .pickedByTeams(new ArrayList<>(List.of(100L))).build();
        when(teamStatsRepository.findByPokemonId(1L)).thenReturn(Optional.of(existing));
        ArgumentCaptor<TeamStatsDocument> captor = ArgumentCaptor.forClass(TeamStatsDocument.class);

        adapter.recordPick(1L, "Pikachu", 100L);

        verify(teamStatsRepository).save(captor.capture());
        assertThat(captor.getValue().getTimesPicked()).isEqualTo(2L);
        assertThat(captor.getValue().getPickedByTeams()).containsExactly(100L);
    }

    @Test
    @DisplayName("findTopViewed: mapea los documentos a resumenes de estadisticas")
    void findTopViewed_mapsDocuments() {
        PokemonViewDocument doc = PokemonViewDocument.builder()
                .pokemonId(1L).pokemonName("Pikachu").viewCount(5L).build();
        when(mongoTemplate.find(any(Query.class), eq(PokemonViewDocument.class))).thenReturn(List.of(doc));

        List<PokemonStatsSummary> result = adapter.findTopViewed(10);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getViewCount()).isEqualTo(5L);
    }

    @Test
    @DisplayName("findTopPicked: mapea los documentos a resumenes de estadisticas")
    void findTopPicked_mapsDocuments() {
        TeamStatsDocument doc = TeamStatsDocument.builder()
                .pokemonId(1L).pokemonName("Pikachu").timesPicked(3L).build();
        when(mongoTemplate.find(any(Query.class), eq(TeamStatsDocument.class))).thenReturn(List.of(doc));

        List<PokemonStatsSummary> result = adapter.findTopPicked(10);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTimesPicked()).isEqualTo(3L);
    }
}
