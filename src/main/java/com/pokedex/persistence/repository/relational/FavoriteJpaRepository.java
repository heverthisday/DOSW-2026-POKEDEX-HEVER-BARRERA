package com.pokedex.persistence.repository.relational;

import com.pokedex.persistence.entity.relational.FavoriteEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FavoriteJpaRepository extends JpaRepository<FavoriteEntity, FavoriteEntity.FavoriteId> {

    @EntityGraph(attributePaths = {"pokemon", "pokemon.types", "pokemon.region"})
    List<FavoriteEntity> findByUser_Id(Long userId);

    boolean existsByUser_IdAndPokemon_Id(Long userId, Long pokemonId);

    void deleteByUser_IdAndPokemon_Id(Long userId, Long pokemonId);
}
