package com.pokedex.persistence.adapter;

import com.pokedex.core.exception.ResourceNotFoundException;
import com.pokedex.core.model.Pokemon;
import com.pokedex.core.model.Team;
import com.pokedex.core.port.TeamPersistencePort;
import com.pokedex.persistence.entity.relational.PokemonEntity;
import com.pokedex.persistence.entity.relational.TeamEntity;
import com.pokedex.persistence.entity.relational.UserEntity;
import com.pokedex.persistence.mapper.TeamPersistenceMapper;
import com.pokedex.persistence.repository.relational.TeamJpaRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TeamPersistenceAdapter implements TeamPersistencePort {

    private final TeamJpaRepository repository;
    private final TeamPersistenceMapper mapper;
    private final EntityManager entityManager;

    @Override
    public List<Team> findByUser(Long userId) {
        return repository.findByUser_Id(userId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Team> findById(Long id) {
        return repository.findWithDetailsById(id).map(mapper::toDomain);
    }

    @Override
    public Team save(Team team) {
        UserEntity userRef = entityManager.getReference(UserEntity.class, team.getUserId());
        List<PokemonEntity> pokemonRefs = team.getPokemons().stream()
                .map(Pokemon::getId)
                .map(id -> entityManager.getReference(PokemonEntity.class, id))
                .toList();

        TeamEntity toSave = TeamEntity.builder()
                .id(team.getId()) // null en creación -> IDENTITY genera uno nuevo
                .user(userRef)
                .name(team.getName())
                .pokemons(pokemonRefs)
                .build();

        return mapper.toDomain(repository.save(toSave));
    }

    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Team", "id", id);
        }
        repository.deleteById(id);
    }
}
