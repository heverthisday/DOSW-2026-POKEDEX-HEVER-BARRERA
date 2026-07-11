package com.pokedex.persistence.repository.relational;

import com.pokedex.persistence.entity.relational.PokemonEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PokemonJpaRepository extends JpaRepository<PokemonEntity, Long> {

    @EntityGraph(attributePaths = {"types", "stats", "region"})
    Optional<PokemonEntity> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"types", "region"})
    Page<PokemonEntity> findAll(Pageable pageable);

    boolean existsByNationalNumber(Integer nationalNumber);
}
