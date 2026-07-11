package com.pokedex.persistence.adapter;

import com.pokedex.core.exception.BusinessException;
import com.pokedex.core.exception.ResourceNotFoundException;
import com.pokedex.core.model.Pokemon;
import com.pokedex.core.model.PokemonStats;
import com.pokedex.core.port.PokemonPersistencePort;
import com.pokedex.persistence.entity.relational.PokemonEntity;
import com.pokedex.persistence.entity.relational.PokemonStatsEntity;
import com.pokedex.persistence.entity.relational.RegionEntity;
import com.pokedex.persistence.entity.relational.TypeEntity;
import com.pokedex.persistence.mapper.PokemonPersistenceMapper;
import com.pokedex.persistence.repository.relational.PokemonJpaRepository;
import com.pokedex.persistence.repository.relational.PokemonStatsJpaRepository;
import com.pokedex.persistence.repository.relational.RegionJpaRepository;
import com.pokedex.persistence.repository.relational.TypeJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class PokemonPersistenceAdapter implements PokemonPersistencePort {

    private final PokemonJpaRepository repository;
    private final RegionJpaRepository regionRepository;
    private final TypeJpaRepository typeRepository;
    private final PokemonStatsJpaRepository statsRepository;
    private final PokemonPersistenceMapper mapper;

    @Override
    public Optional<Pokemon> findById(Long id) {
        return repository.findWithDetailsById(id).map(mapper::toDomain);
    }

    @Override
    public Page<Pokemon> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public boolean existsByNationalNumber(Integer number) {
        return repository.existsByNationalNumber(number);
    }

    @Override
    @Transactional
    public Pokemon save(Pokemon pokemon) {
        RegionEntity region = resolveRegion(pokemon.getRegionId());
        Set<TypeEntity> types = resolveTypes(pokemon.getTypes());

        PokemonEntity entity = PokemonEntity.builder()
                .id(pokemon.getId()) // null en creación -> IDENTITY genera uno nuevo
                .nationalNumber(pokemon.getNationalNumber())
                .name(pokemon.getName())
                .description(pokemon.getDescription())
                .imageUrl(pokemon.getImageUrl())
                .generation(pokemon.getGeneration())
                .hasMega(Boolean.TRUE.equals(pokemon.getHasMega()))
                .region(region)
                .types(types)
                .build();

        PokemonEntity saved = repository.save(entity);
        saveStats(saved.getId(), pokemon.getStats());

        // Reusamos los datos ya validados del dominio en vez de otro round-trip a BD.
        return mapper.toDomain(saved).toBuilder()
                .id(saved.getId())
                .stats(pokemon.getStats())
                .build();
    }

    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Pokemon", "id", id);
        }
        repository.deleteById(id);
    }

    private RegionEntity resolveRegion(Long regionId) {
        if (regionId == null) {
            return null;
        }
        return regionRepository.findById(regionId)
                .orElseThrow(() -> new ResourceNotFoundException("Region", "id", regionId));
    }

    private Set<TypeEntity> resolveTypes(List<String> typeNames) {
        if (typeNames == null || typeNames.isEmpty()) {
            return Set.of();
        }
        List<TypeEntity> found = typeRepository.findByNameIgnoreCaseIn(typeNames);
        if (found.size() != typeNames.size()) {
            throw new BusinessException(
                    "Uno o mas tipos no existen en el catalogo: " + typeNames, "INVALID_TYPE");
        }
        return new LinkedHashSet<>(found);
    }

    private void saveStats(Long pokemonId, PokemonStats stats) {
        // Simplifica el caso "update": borra el registro anterior (si existe) y crea uno nuevo,
        // en vez de mutar in-place (la entidad JPA no expone setters, ver guia de Lombok del plan).
        statsRepository.deleteByPokemon_Id(pokemonId);
        if (stats == null) {
            return;
        }

        PokemonEntity pokemonRef = repository.getReferenceById(pokemonId);
        PokemonStatsEntity statsEntity = PokemonStatsEntity.builder()
                .pokemon(pokemonRef)
                .hp(stats.getHp())
                .attack(stats.getAttack())
                .defense(stats.getDefense())
                .specialAttack(stats.getSpecialAttack())
                .specialDefense(stats.getSpecialDefense())
                .speed(stats.getSpeed())
                .build();
        statsRepository.save(statsEntity);
    }
}
