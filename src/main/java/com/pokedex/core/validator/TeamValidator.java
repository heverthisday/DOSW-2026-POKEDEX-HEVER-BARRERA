package com.pokedex.core.validator;

import com.pokedex.core.exception.BusinessException;
import com.pokedex.core.model.Team;
import org.springframework.stereotype.Component;

@Component
public class TeamValidator {

    private static final int MAX_TEAM_SIZE = 6;

    public void validate(Team team) {
        if (team.getPokemons() == null || team.getPokemons().isEmpty()) {
            throw new BusinessException("El equipo debe tener al menos un Pokemon", "EMPTY_TEAM");
        }
        if (team.getPokemons().size() > MAX_TEAM_SIZE) {
            throw new BusinessException(
                    "Un equipo puede tener maximo " + MAX_TEAM_SIZE + " Pokemon", "TEAM_SIZE_EXCEEDED");
        }
    }
}
