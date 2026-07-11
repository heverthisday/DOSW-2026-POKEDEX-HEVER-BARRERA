package com.pokedex.core.port;

import com.pokedex.core.model.Team;

import java.util.List;
import java.util.Optional;

public interface TeamPersistencePort {

    List<Team> findByUser(Long userId);

    Optional<Team> findById(Long id);

    Team save(Team team);

    void deleteById(Long id);
}
