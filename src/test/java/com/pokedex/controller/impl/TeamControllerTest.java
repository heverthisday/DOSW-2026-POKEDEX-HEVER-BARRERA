package com.pokedex.controller.impl;

import com.pokedex.controller.dto.request.TeamRequest;
import com.pokedex.controller.dto.response.TeamResponse;
import com.pokedex.controller.mapper.TeamDtoMapper;
import com.pokedex.core.model.Team;
import com.pokedex.core.service.interfaces.TeamService;
import com.pokedex.security.CurrentUserProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeamControllerTest {

    @Mock
    private TeamService teamService;
    @Mock
    private TeamDtoMapper mapper;
    @Mock
    private CurrentUserProvider currentUserProvider;

    @InjectMocks
    private TeamController controller;

    @Test
    @DisplayName("findMyTeams: retorna los equipos del usuario autenticado")
    void findMyTeams_returnsMapped() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(10L);
        Team team = Team.builder().id(1L).name("Equipo").build();
        TeamResponse response = new TeamResponse(1L, "Equipo", List.of());
        when(teamService.findByUser(10L)).thenReturn(List.of(team));
        when(mapper.toResponseList(List.of(team))).thenReturn(List.of(response));

        ResponseEntity<List<TeamResponse>> result = controller.findMyTeams();

        assertThat(result.getBody()).containsExactly(response);
    }

    @Test
    @DisplayName("findById: retorna el equipo mapeado")
    void findById_returnsMapped() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(10L);
        Team team = Team.builder().id(1L).name("Equipo").build();
        TeamResponse response = new TeamResponse(1L, "Equipo", List.of());
        when(teamService.findById(1L, 10L)).thenReturn(team);
        when(mapper.toResponse(team)).thenReturn(response);

        ResponseEntity<TeamResponse> result = controller.findById(1L);

        assertThat(result.getBody()).isEqualTo(response);
    }

    @Test
    @DisplayName("create: asigna el usuario autenticado y retorna 201")
    void create_returnsCreated() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(10L);
        TeamRequest request = new TeamRequest("Equipo", List.of(1L));
        Team domain = Team.builder().name("Equipo").build();
        Team created = Team.builder().id(1L).userId(10L).name("Equipo").build();
        TeamResponse response = new TeamResponse(1L, "Equipo", List.of());

        when(mapper.toDomain(request)).thenReturn(domain);
        when(teamService.create(any(Team.class))).thenReturn(created);
        when(mapper.toResponse(created)).thenReturn(response);

        ResponseEntity<TeamResponse> result = controller.create(request);

        assertThat(result.getStatusCode().value()).isEqualTo(201);
        assertThat(result.getBody()).isEqualTo(response);
    }

    @Test
    @DisplayName("update: retorna el equipo actualizado")
    void update_returnsUpdated() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(10L);
        TeamRequest request = new TeamRequest("Nuevo", List.of(1L));
        Team domain = Team.builder().name("Nuevo").build();
        Team updated = Team.builder().id(1L).name("Nuevo").build();
        TeamResponse response = new TeamResponse(1L, "Nuevo", List.of());

        when(mapper.toDomain(request)).thenReturn(domain);
        when(teamService.update(1L, domain, 10L)).thenReturn(updated);
        when(mapper.toResponse(updated)).thenReturn(response);

        ResponseEntity<TeamResponse> result = controller.update(1L, request);

        assertThat(result.getBody()).isEqualTo(response);
    }

    @Test
    @DisplayName("delete: retorna 204 sin contenido")
    void delete_returnsNoContent() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(10L);

        ResponseEntity<Void> result = controller.delete(1L);

        assertThat(result.getStatusCode().value()).isEqualTo(204);
        verify(teamService).delete(1L, 10L);
    }
}
