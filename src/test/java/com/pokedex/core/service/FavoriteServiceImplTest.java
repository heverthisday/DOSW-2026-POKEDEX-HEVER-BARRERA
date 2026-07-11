package com.pokedex.core.service;

import com.pokedex.core.exception.DuplicateResourceException;
import com.pokedex.core.exception.ResourceNotFoundException;
import com.pokedex.core.model.Pokemon;
import com.pokedex.core.port.FavoritePersistencePort;
import com.pokedex.core.port.PokemonPersistencePort;
import com.pokedex.core.service.impl.FavoriteServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceImplTest {

    @Mock
    private FavoritePersistencePort favoritePort;

    @Mock
    private PokemonPersistencePort pokemonPort;

    @InjectMocks
    private FavoriteServiceImpl service;

    private Pokemon pikachu;

    @BeforeEach
    void setUp() {
        pikachu = Pokemon.builder().id(1L).name("Pikachu").build();
    }

    @Test
    @DisplayName("add: agrega el favorito cuando el Pokemon existe y no estaba repetido")
    void add_valid_addsFavorite() {
        when(pokemonPort.findById(1L)).thenReturn(Optional.of(pikachu));
        when(favoritePort.exists(10L, 1L)).thenReturn(false);

        service.add(10L, 1L);

        verify(favoritePort).add(10L, 1L);
    }

    @Test
    @DisplayName("add: lanza ResourceNotFoundException si el Pokemon no existe")
    void add_pokemonNotFound_throws() {
        when(pokemonPort.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.add(10L, 99L));
        verify(favoritePort, never()).add(anyLong(), anyLong());
    }

    @Test
    @DisplayName("add: lanza DuplicateResourceException si ya era favorito")
    void add_alreadyFavorite_throws() {
        when(pokemonPort.findById(1L)).thenReturn(Optional.of(pikachu));
        when(favoritePort.exists(10L, 1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> service.add(10L, 1L));
        verify(favoritePort, never()).add(anyLong(), anyLong());
    }

    @Test
    @DisplayName("remove: elimina el favorito cuando existe")
    void remove_existing_removes() {
        when(favoritePort.exists(10L, 1L)).thenReturn(true);

        service.remove(10L, 1L);

        verify(favoritePort).remove(10L, 1L);
    }

    @Test
    @DisplayName("remove: lanza ResourceNotFoundException si no era favorito")
    void remove_notFavorite_throws() {
        when(favoritePort.exists(10L, 1L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.remove(10L, 1L));
        verify(favoritePort, never()).remove(anyLong(), anyLong());
    }

    @Test
    @DisplayName("findByUser: retorna la lista de favoritos del usuario")
    void findByUser_returnsFavorites() {
        when(favoritePort.findByUser(10L)).thenReturn(List.of(pikachu));

        List<Pokemon> result = service.findByUser(10L);

        assertThat(result).containsExactly(pikachu);
    }
}
