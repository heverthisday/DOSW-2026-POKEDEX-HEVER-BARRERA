package com.pokedex.persistence.adapter;

import com.pokedex.core.exception.ResourceNotFoundException;
import com.pokedex.core.model.Pokemon;
import com.pokedex.core.model.Team;
import com.pokedex.persistence.entity.relational.PokemonEntity;
import com.pokedex.persistence.entity.relational.TeamEntity;
import com.pokedex.persistence.entity.relational.UserEntity;
import com.pokedex.persistence.mapper.TeamPersistenceMapper;
import com.pokedex.persistence.repository.relational.TeamJpaRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeamPersistenceAdapterTest {

    @Mock
    private TeamJpaRepository repository;
    @Mock
    private TeamPersistenceMapper mapper;
    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private TeamPersistenceAdapter adapter;

    @Test
    @DisplayName("findByUser: mapea todos los equipos del usuario")
    void findByUser_mapsToDomain() {
        TeamEntity entity = TeamEntity.builder().id(1L).name("Equipo").build();
        Team domain = Team.builder().id(1L).name("Equipo").build();
        when(repository.findByUser_Id(10L)).thenReturn(List.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        List<Team> result = adapter.findByUser(10L);

        assertThat(result).containsExactly(domain);
    }

    @Test
    @DisplayName("findById: retorna vacio si no existe")
    void findById_notFound_returnsEmpty() {
        when(repository.findWithDetailsById(99L)).thenReturn(Optional.empty());

        assertThat(adapter.findById(99L)).isEmpty();
    }

    @Test
    @DisplayName("save: arma las referencias y guarda el equipo")
    void save_buildsReferencesAndSaves() {
        Pokemon pikachu = Pokemon.builder().id(1L).name("Pikachu").build();
        Team input = Team.builder().userId(10L).name("Equipo").pokemons(List.of(pikachu)).build();

        TeamEntity savedEntity = TeamEntity.builder().id(100L).name("Equipo").build();
        Team mappedDomain = Team.builder().id(100L).name("Equipo").build();

        when(entityManager.getReference(UserEntity.class, 10L)).thenReturn(mock(UserEntity.class));
        when(entityManager.getReference(PokemonEntity.class, 1L)).thenReturn(mock(PokemonEntity.class));
        when(repository.save(any(TeamEntity.class))).thenReturn(savedEntity);
        when(mapper.toDomain(savedEntity)).thenReturn(mappedDomain);

        Team result = adapter.save(input);

        assertThat(result.getId()).isEqualTo(100L);
    }

    @Test
    @DisplayName("deleteById: elimina cuando el equipo existe")
    void deleteById_existing_deletes() {
        when(repository.existsById(1L)).thenReturn(true);

        adapter.deleteById(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteById: lanza ResourceNotFoundException si no existe")
    void deleteById_notExisting_throws() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> adapter.deleteById(99L));
    }
}
