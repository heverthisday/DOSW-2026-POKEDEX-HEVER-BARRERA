package com.pokedex.core.port;

import com.pokedex.core.model.Pokemon;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Puerto de persistencia definido por el Core.
 * La capa persistence lo implementa (PokemonPersistenceAdapter),
 * cumpliendo el principio de Inversion de Dependencias.
 */
public interface PokemonPersistencePort {

    Optional<Pokemon> findById(Long id);

    Page<Pokemon> findAll(Pageable pageable);

    boolean existsByNationalNumber(Integer number);

    Pokemon save(Pokemon pokemon);

    void deleteById(Long id);
}
