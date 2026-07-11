package com.pokedex.core.service.impl;

import com.pokedex.core.exception.ResourceNotFoundException;
import com.pokedex.core.model.Pokemon;
import com.pokedex.core.model.Team;
import com.pokedex.core.port.TeamPersistencePort;
import com.pokedex.core.service.interfaces.StatsService;
import com.pokedex.core.service.interfaces.TeamService;
import com.pokedex.core.validator.TeamValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeamServiceImpl implements TeamService {

    private final TeamPersistencePort teamPort;
    private final TeamValidator teamValidator;
    private final StatsService statsService;

    @Override
    public List<Team> findByUser(Long userId) {
        return teamPort.findByUser(userId);
    }

    @Override
    public Team findById(Long id, Long requestingUserId) {
        Team team = teamPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team", "id", id));
        assertOwnership(team, requestingUserId);
        return team;
    }

    @Override
    @Transactional
    public Team create(Team team) {
        teamValidator.validate(team);
        Team saved = teamPort.save(team);
        for (Pokemon p : saved.getPokemons()) {
            statsService.recordPick(p.getId(), p.getName(), saved.getId());
        }
        return saved;
    }

    @Override
    @Transactional
    public Team update(Long id, Team team, Long requestingUserId) {
        findById(id, requestingUserId); // valida existencia y ownership
        teamValidator.validate(team);
        return teamPort.save(team.toBuilder().id(id).userId(requestingUserId).build());
    }

    @Override
    @Transactional
    public void delete(Long id, Long requestingUserId) {
        findById(id, requestingUserId); // valida existencia y ownership
        teamPort.deleteById(id);
    }

    private void assertOwnership(Team team, Long requestingUserId) {
        if (!team.getUserId().equals(requestingUserId)) {
            throw new AccessDeniedException("Este equipo no pertenece al usuario autenticado");
        }
    }
}
