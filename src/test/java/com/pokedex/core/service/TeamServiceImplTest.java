package com.pokedex.core.service;

import com.pokedex.core.model.Pokemon;
import com.pokedex.core.model.Team;
import com.pokedex.core.port.TeamPersistencePort;
import com.pokedex.core.service.impl.TeamServiceImpl;
import com.pokedex.core.service.interfaces.StatsService;
import com.pokedex.core.validator.TeamValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeamServiceImplTest {

    @Mock
    private TeamPersistencePort teamPort;

    @Mock
    private StatsService statsService;

    private TeamValidator teamValidator;

    private TeamServiceImpl service;

    private Pokemon pikachu;
    private Pokemon charmander;

    @BeforeEach
    void setUp() {
        teamValidator = new TeamValidator();
        service = new TeamServiceImpl(teamPort, teamValidator, statsService);

        pikachu = Pokemon.builder().id(1L).name("Pikachu").build();
        charmander = Pokemon.builder().id(2L).name("Charmander").build();
    }

    @Test
    @DisplayName("create: guarda el equipo y registra un pick por cada Pokemon")
    void create_validTeam_savesAndRecordsPicks() {
        Team input = Team.builder().userId(10L).name("Equipo").pokemons(List.of(pikachu, charmander)).build();
        Team saved = input.toBuilder().id(100L).build();
        when(teamPort.save(input)).thenReturn(saved);

        Team result = service.create(input);

        assertThat(result.getId()).isEqualTo(100L);
        verify(statsService).recordPick(1L, "Pikachu", 100L);
        verify(statsService).recordPick(2L, "Charmander", 100L);
    }

    @Test
    @DisplayName("create: rechaza un equipo vacio")
    void create_emptyTeam_throws() {
        Team input = Team.builder().userId(10L).name("Equipo").pokemons(List.of()).build();

        assertThrows(RuntimeException.class, () -> service.create(input));
        verify(teamPort, never()).save(any());
    }

    @Test
    @DisplayName("create: rechaza un equipo con mas de 6 Pokemon")
    void create_tooManyPokemon_throws() {
        List<Pokemon> seven = List.of(pikachu, charmander, pikachu, charmander, pikachu, charmander, pikachu);
        Team input = Team.builder().userId(10L).name("Equipo").pokemons(seven).build();

        assertThrows(RuntimeException.class, () -> service.create(input));
        verify(teamPort, never()).save(any());
    }

    @Test
    @DisplayName("findById: retorna el equipo cuando pertenece al usuario")
    void findById_owner_returnsTeam() {
        Team team = Team.builder().id(1L).userId(10L).name("Equipo").pokemons(List.of(pikachu)).build();
        when(teamPort.findById(1L)).thenReturn(Optional.of(team));

        Team result = service.findById(1L, 10L);

        assertThat(result.getName()).isEqualTo("Equipo");
    }

    @Test
    @DisplayName("findById: lanza AccessDeniedException si el equipo es de otro usuario")
    void findById_notOwner_throwsAccessDenied() {
        Team team = Team.builder().id(1L).userId(10L).name("Equipo").pokemons(List.of(pikachu)).build();
        when(teamPort.findById(1L)).thenReturn(Optional.of(team));

        assertThrows(AccessDeniedException.class, () -> service.findById(1L, 99L));
    }

    @Test
    @DisplayName("findByUser: delega directo al puerto de persistencia")
    void findByUser_delegatesToPort() {
        when(teamPort.findByUser(10L)).thenReturn(List.of());

        List<Team> result = service.findByUser(10L);

        assertThat(result).isEmpty();
        verify(teamPort).findByUser(10L);
    }

    @Test
    @DisplayName("update: valida ownership y guarda el equipo actualizado")
    void update_owner_updatesTeam() {
        Team existing = Team.builder().id(1L).userId(10L).name("Viejo").pokemons(List.of(pikachu)).build();
        when(teamPort.findById(1L)).thenReturn(Optional.of(existing));

        Team toUpdate = Team.builder().name("Nuevo").pokemons(List.of(pikachu, charmander)).build();
        Team saved = toUpdate.toBuilder().id(1L).userId(10L).build();
        when(teamPort.save(any(Team.class))).thenReturn(saved);

        Team result = service.update(1L, toUpdate, 10L);

        assertThat(result.getName()).isEqualTo("Nuevo");
    }

    @Test
    @DisplayName("delete: borra el equipo cuando el usuario es el dueno")
    void delete_owner_deletes() {
        Team team = Team.builder().id(1L).userId(10L).name("Equipo").pokemons(List.of(pikachu)).build();
        when(teamPort.findById(1L)).thenReturn(Optional.of(team));

        service.delete(1L, 10L);

        verify(teamPort).deleteById(1L);
    }
}
