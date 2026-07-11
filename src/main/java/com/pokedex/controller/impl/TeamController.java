package com.pokedex.controller.impl;

import com.pokedex.controller.api.TeamApi;
import com.pokedex.controller.dto.request.TeamRequest;
import com.pokedex.controller.dto.response.TeamResponse;
import com.pokedex.controller.mapper.TeamDtoMapper;
import com.pokedex.core.model.Team;
import com.pokedex.core.service.interfaces.TeamService;
import com.pokedex.security.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class TeamController implements TeamApi {

    private final TeamService teamService;
    private final TeamDtoMapper mapper;
    private final CurrentUserProvider currentUserProvider;

    @Override
    public ResponseEntity<List<TeamResponse>> findMyTeams() {
        Long userId = currentUserProvider.getCurrentUserId();
        return ResponseEntity.ok(mapper.toResponseList(teamService.findByUser(userId)));
    }

    @Override
    public ResponseEntity<TeamResponse> findById(Long id) {
        Team team = teamService.findById(id, currentUserProvider.getCurrentUserId());
        return ResponseEntity.ok(mapper.toResponse(team));
    }

    @Override
    public ResponseEntity<TeamResponse> create(TeamRequest request) {
        Long userId = currentUserProvider.getCurrentUserId();
        Team toCreate = mapper.toDomain(request).toBuilder().userId(userId).build();
        Team created = teamService.create(toCreate);
        return ResponseEntity.created(URI.create("/v1/teams/" + created.getId()))
                .body(mapper.toResponse(created));
    }

    @Override
    public ResponseEntity<TeamResponse> update(Long id, TeamRequest request) {
        Long userId = currentUserProvider.getCurrentUserId();
        Team updated = teamService.update(id, mapper.toDomain(request), userId);
        return ResponseEntity.ok(mapper.toResponse(updated));
    }

    @Override
    public ResponseEntity<Void> delete(Long id) {
        teamService.delete(id, currentUserProvider.getCurrentUserId());
        return ResponseEntity.noContent().build();
    }
}
