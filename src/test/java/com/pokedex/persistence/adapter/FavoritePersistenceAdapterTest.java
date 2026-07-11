package com.pokedex.persistence.adapter;

import com.pokedex.core.model.Pokemon;
import com.pokedex.persistence.entity.relational.FavoriteEntity;
import com.pokedex.persistence.entity.relational.PokemonEntity;
import com.pokedex.persistence.entity.relational.UserEntity;
import com.pokedex.persistence.mapper.PokemonPersistenceMapper;
import com.pokedex.persistence.repository.relational.FavoriteJpaRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FavoritePersistenceAdapterTest {

    @Mock
    private FavoriteJpaRepository favoriteRepository;
    @Mock
    private PokemonPersistenceMapper pokemonMapper;
    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private FavoritePersistenceAdapter adapter;

    @Test
    @DisplayName("findByUser: mapea cada favorito a su Pokemon de dominio")
    void findByUser_mapsToDomain() {
        PokemonEntity pokemonEntity = PokemonEntity.builder().id(1L).name("Pikachu").build();
        FavoriteEntity favorite = FavoriteEntity.builder()
                .id(new FavoriteEntity.FavoriteId(10L, 1L)).pokemon(pokemonEntity).build();
        Pokemon domain = Pokemon.builder().id(1L).name("Pikachu").build();

        when(favoriteRepository.findByUser_Id(10L)).thenReturn(List.of(favorite));
        when(pokemonMapper.toDomain(pokemonEntity)).thenReturn(domain);

        List<Pokemon> result = adapter.findByUser(10L);

        assertThat(result).containsExactly(domain);
    }

    @Test
    @DisplayName("exists: delega al repositorio")
    void exists_delegates() {
        when(favoriteRepository.existsByUser_IdAndPokemon_Id(10L, 1L)).thenReturn(true);

        assertThat(adapter.exists(10L, 1L)).isTrue();
    }

    @Test
    @DisplayName("add: crea la referencia y guarda el favorito")
    void add_savesFavorite() {
        when(entityManager.getReference(UserEntity.class, 10L)).thenReturn(mock(UserEntity.class));
        when(entityManager.getReference(PokemonEntity.class, 1L)).thenReturn(mock(PokemonEntity.class));

        adapter.add(10L, 1L);

        verify(favoriteRepository).save(any(FavoriteEntity.class));
    }

    @Test
    @DisplayName("remove: delega al repositorio")
    void remove_delegates() {
        adapter.remove(10L, 1L);

        verify(favoriteRepository).deleteByUser_IdAndPokemon_Id(10L, 1L);
    }
}
