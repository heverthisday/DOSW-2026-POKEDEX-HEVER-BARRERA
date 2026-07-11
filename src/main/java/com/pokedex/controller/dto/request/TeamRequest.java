package com.pokedex.controller.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record TeamRequest(

        @NotBlank(message = "El nombre del equipo es obligatorio")
        @Size(max = 100)
        String name,

        @NotEmpty(message = "El equipo debe tener al menos un Pokemon")
        @Size(max = 6, message = "Un equipo puede tener maximo 6 Pokemon")
        List<Long> pokemonIds
) {}
