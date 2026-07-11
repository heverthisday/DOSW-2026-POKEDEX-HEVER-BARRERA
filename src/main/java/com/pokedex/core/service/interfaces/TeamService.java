package com.pokedex.core.service.interfaces;

import com.pokedex.core.model.Team;

import java.util.List;

public interface TeamService {

    List<Team> findByUser(Long userId);

    Team findById(Long id, Long requestingUserId);

    Team create(Team team);

    Team update(Long id, Team team, Long requestingUserId);

    void delete(Long id, Long requestingUserId);
}
