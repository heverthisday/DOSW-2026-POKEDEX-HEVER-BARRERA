package com.pokedex.persistence.repository.relational;

import com.pokedex.persistence.entity.relational.TypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TypeJpaRepository extends JpaRepository<TypeEntity, Long> {

    Optional<TypeEntity> findByNameIgnoreCase(String name);

    List<TypeEntity> findByNameIgnoreCaseIn(List<String> names);
}
