package com.pokedex.persistence.repository.relational;

import com.pokedex.persistence.entity.relational.TeamEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeamJpaRepository extends JpaRepository<TeamEntity, Long> {

    @EntityGraph(attributePaths = {"pokemons", "pokemons.types", "pokemons.region", "user"})
    List<TeamEntity> findByUser_Id(Long userId);

    @EntityGraph(attributePaths = {"pokemons", "pokemons.types", "pokemons.region", "user"})
    Optional<TeamEntity> findWithDetailsById(Long id);
}
