package com.pokedex.persistence.adapter;

import com.pokedex.core.model.Pokemon;
import com.pokedex.core.port.FavoritePersistencePort;
import com.pokedex.persistence.entity.relational.FavoriteEntity;
import com.pokedex.persistence.entity.relational.PokemonEntity;
import com.pokedex.persistence.entity.relational.UserEntity;
import com.pokedex.persistence.mapper.PokemonPersistenceMapper;
import com.pokedex.persistence.repository.relational.FavoriteJpaRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FavoritePersistenceAdapter implements FavoritePersistencePort {

    private final FavoriteJpaRepository favoriteRepository;
    private final PokemonPersistenceMapper pokemonMapper;
    private final EntityManager entityManager;
    // Nota: usamos EntityManager.getReference(...) en vez de PokemonJpaRepository/UserJpaRepository
    // para crear referencias proxy sin ir a BD (evita un SELECT innecesario antes del INSERT).

    @Override
    public List<Pokemon> findByUser(Long userId) {
        return favoriteRepository.findByUser_Id(userId).stream()
                .map(f -> pokemonMapper.toDomain(f.getPokemon()))
                .toList();
    }

    @Override
    public boolean exists(Long userId, Long pokemonId) {
        return favoriteRepository.existsByUser_IdAndPokemon_Id(userId, pokemonId);
    }

    @Override
    public void add(Long userId, Long pokemonId) {
        UserEntity user = entityManager.getReference(UserEntity.class, userId);
        PokemonEntity pokemon = entityManager.getReference(PokemonEntity.class, pokemonId);

        FavoriteEntity favorite = FavoriteEntity.builder()
                .id(new FavoriteEntity.FavoriteId(userId, pokemonId))
                .user(user)
                .pokemon(pokemon)
                .build();
        favoriteRepository.save(favorite);
    }

    @Override
    public void remove(Long userId, Long pokemonId) {
        favoriteRepository.deleteByUser_IdAndPokemon_Id(userId, pokemonId);
    }
}
