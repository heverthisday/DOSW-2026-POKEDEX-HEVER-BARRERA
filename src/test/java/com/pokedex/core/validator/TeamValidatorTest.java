package com.pokedex.core.validator;

import com.pokedex.core.exception.BusinessException;
import com.pokedex.core.model.Pokemon;
import com.pokedex.core.model.Team;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TeamValidatorTest {

    private final TeamValidator validator = new TeamValidator();

    @Test
    @DisplayName("validate: acepta un equipo con 1 a 6 Pokemon")
    void validate_validSize_doesNotThrow() {
        Team team = Team.builder().name("Equipo").pokemons(List.of(pokemon(1L))).build();

        assertThatCode(() -> validator.validate(team)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("validate: rechaza un equipo sin Pokemon")
    void validate_emptyTeam_throws() {
        Team team = Team.builder().name("Equipo").pokemons(Collections.emptyList()).build();

        assertThrows(BusinessException.class, () -> validator.validate(team));
    }

    @Test
    @DisplayName("validate: rechaza un equipo con mas de 6 Pokemon")
    void validate_tooManyPokemon_throws() {
        Team team = Team.builder().name("Equipo")
                .pokemons(List.of(pokemon(1L), pokemon(2L), pokemon(3L), pokemon(4L), pokemon(5L), pokemon(6L), pokemon(7L)))
                .build();

        assertThrows(BusinessException.class, () -> validator.validate(team));
    }

    @Test
    @DisplayName("validate: rechaza un equipo con lista de Pokemon nula")
    void validate_nullPokemons_throws() {
        Team team = Team.builder().name("Equipo").pokemons(null).build();

        assertThrows(BusinessException.class, () -> validator.validate(team));
    }

    private Pokemon pokemon(Long id) {
        return Pokemon.builder().id(id).name("Pokemon" + id).build();
    }
}
