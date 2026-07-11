package com.pokedex.controller.impl;

import com.pokedex.controller.dto.response.PokemonResponse;
import com.pokedex.controller.mapper.PokemonDtoMapper;
import com.pokedex.core.model.Pokemon;
import com.pokedex.core.service.interfaces.FavoriteService;
import com.pokedex.security.CurrentUserProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FavoriteControllerTest {

    @Mock
    private FavoriteService favoriteService;
    @Mock
    private PokemonDtoMapper pokemonMapper;
    @Mock
    private CurrentUserProvider currentUserProvider;

    @InjectMocks
    private FavoriteController controller;

    @Test
    @DisplayName("findMyFavorites: retorna los favoritos mapeados")
    void findMyFavorites_returnsMapped() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(10L);
        Pokemon pikachu = Pokemon.builder().id(1L).name("Pikachu").build();
        PokemonResponse response = new PokemonResponse(1L, 25, "Pikachu", null, "url", List.of("Electric"), "Kanto", 1, false, null);
        when(favoriteService.findByUser(10L)).thenReturn(List.of(pikachu));
        when(pokemonMapper.toResponseList(List.of(pikachu))).thenReturn(List.of(response));

        ResponseEntity<List<PokemonResponse>> result = controller.findMyFavorites();

        assertThat(result.getBody()).containsExactly(response);
    }

    @Test
    @DisplayName("add: retorna 201 y delega al servicio")
    void add_returnsCreated() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(10L);

        ResponseEntity<Void> result = controller.add(1L);

        assertThat(result.getStatusCode().value()).isEqualTo(201);
        verify(favoriteService).add(10L, 1L);
    }

    @Test
    @DisplayName("remove: retorna 204 y delega al servicio")
    void remove_returnsNoContent() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(10L);

        ResponseEntity<Void> result = controller.remove(1L);

        assertThat(result.getStatusCode().value()).isEqualTo(204);
        verify(favoriteService).remove(10L, 1L);
    }
}
