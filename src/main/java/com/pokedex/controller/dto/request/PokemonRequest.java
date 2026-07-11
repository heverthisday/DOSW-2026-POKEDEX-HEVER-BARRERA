package com.pokedex.controller.dto.request;

import jakarta.validation.constraints.*;

import java.util.List;

public record PokemonRequest(

        @NotNull(message = "El numero nacional es obligatorio")
        @Min(value = 1, message = "El numero debe ser mayor a 0")
        Integer nationalNumber,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
        String name,

        String description,

        @NotBlank(message = "La imagen es obligatoria")
        String imageUrl,

        @NotEmpty(message = "Debe tener al menos un tipo")
        @Size(max = 2, message = "Un Pokemon puede tener maximo 2 tipos")
        List<String> types,

        @NotNull
        Long regionId,

        @NotNull
        @Min(1)
        Integer generation,

        PokemonStatsRequest stats
) {
    public record PokemonStatsRequest(
            @NotNull @Min(0) Integer hp,
            @NotNull @Min(0) Integer attack,
            @NotNull @Min(0) Integer defense,
            @NotNull @Min(0) Integer specialAttack,
            @NotNull @Min(0) Integer specialDefense,
            @NotNull @Min(0) Integer speed
    ) {}
}
