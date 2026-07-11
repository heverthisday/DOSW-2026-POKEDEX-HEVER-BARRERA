package com.pokedex.controller.impl;

import com.pokedex.controller.dto.request.PokemonRequest;
import com.pokedex.controller.dto.response.PokemonResponse;
import com.pokedex.controller.mapper.PokemonDtoMapper;
import com.pokedex.core.model.Pokemon;
import com.pokedex.core.service.interfaces.PokemonService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PokemonControllerTest {

    @Mock
    private PokemonService pokemonService;
    @Mock
    private PokemonDtoMapper mapper;

    @InjectMocks
    private PokemonController controller;

    @BeforeEach
    void setUp() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @DisplayName("findAll: retorna la pagina mapeada a response")
    void findAll_returnsMappedPage() {
        Pokemon pokemon = Pokemon.builder().id(1L).name("Pikachu").build();
        PokemonResponse response = new PokemonResponse(1L, 25, "Pikachu", null, "url", List.of("Electric"), "Kanto", 1, false, null);
        Pageable pageable = Pageable.unpaged();
        when(pokemonService.findAll(pageable)).thenReturn(new PageImpl<>(List.of(pokemon)));
        when(mapper.toResponse(pokemon)).thenReturn(response);

        ResponseEntity<Page<PokemonResponse>> result = controller.findAll(pageable);

        assertThat(result.getBody().getContent()).containsExactly(response);
    }

    @Test
    @DisplayName("findById: retorna el Pokemon mapeado")
    void findById_returnsMapped() {
        Pokemon pokemon = Pokemon.builder().id(1L).name("Pikachu").build();
        PokemonResponse response = new PokemonResponse(1L, 25, "Pikachu", null, "url", List.of("Electric"), "Kanto", 1, false, null);
        when(pokemonService.findById(1L)).thenReturn(pokemon);
        when(mapper.toResponse(pokemon)).thenReturn(response);

        ResponseEntity<PokemonResponse> result = controller.findById(1L);

        assertThat(result.getBody()).isEqualTo(response);
    }

    @Test
    @DisplayName("create: retorna 201 con la ubicacion del recurso creado")
    void create_returnsCreated() {
        PokemonRequest request = new PokemonRequest(25, "Pikachu", null, "url", List.of("Electric"), 1L, 1, null);
        Pokemon domain = Pokemon.builder().name("Pikachu").build();
        Pokemon created = Pokemon.builder().id(1L).name("Pikachu").build();
        PokemonResponse response = new PokemonResponse(1L, 25, "Pikachu", null, "url", List.of("Electric"), "Kanto", 1, false, null);

        when(mapper.toDomain(request)).thenReturn(domain);
        when(pokemonService.create(domain)).thenReturn(created);
        when(mapper.toResponse(created)).thenReturn(response);

        ResponseEntity<PokemonResponse> result = controller.create(request);

        assertThat(result.getStatusCode().value()).isEqualTo(201);
        assertThat(result.getBody()).isEqualTo(response);
    }

    @Test
    @DisplayName("update: retorna el Pokemon actualizado")
    void update_returnsUpdated() {
        PokemonRequest request = new PokemonRequest(25, "Raichu", null, "url", List.of("Electric"), 1L, 1, null);
        Pokemon domain = Pokemon.builder().name("Raichu").build();
        Pokemon updated = Pokemon.builder().id(1L).name("Raichu").build();
        PokemonResponse response = new PokemonResponse(1L, 25, "Raichu", null, "url", List.of("Electric"), "Kanto", 1, false, null);

        when(mapper.toDomain(request)).thenReturn(domain);
        when(pokemonService.update(1L, domain)).thenReturn(updated);
        when(mapper.toResponse(updated)).thenReturn(response);

        ResponseEntity<PokemonResponse> result = controller.update(1L, request);

        assertThat(result.getBody()).isEqualTo(response);
    }

    @Test
    @DisplayName("delete: retorna 204 sin contenido")
    void delete_returnsNoContent() {
        ResponseEntity<Void> result = controller.delete(1L);

        assertThat(result.getStatusCode().value()).isEqualTo(204);
    }
}
