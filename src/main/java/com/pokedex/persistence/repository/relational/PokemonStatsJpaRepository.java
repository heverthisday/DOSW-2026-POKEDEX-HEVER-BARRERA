package com.pokedex.persistence.repository.relational;

import com.pokedex.persistence.entity.relational.PokemonStatsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PokemonStatsJpaRepository extends JpaRepository<PokemonStatsEntity, Long> {

    void deleteByPokemon_Id(Long pokemonId);
}
