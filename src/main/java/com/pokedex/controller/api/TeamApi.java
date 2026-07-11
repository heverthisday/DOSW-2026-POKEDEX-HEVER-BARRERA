package com.pokedex.controller.api;

import com.pokedex.controller.dto.request.TeamRequest;
import com.pokedex.controller.dto.response.TeamResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Teams", description = "Equipos Pokemon del entrenador autenticado (maximo 6 Pokemon por equipo)")
@RequestMapping("/v1/teams")
@SecurityRequirement(name = "Bearer Authentication")
public interface TeamApi {

    @Operation(summary = "Ver mis equipos")
    @GetMapping
    ResponseEntity<List<TeamResponse>> findMyTeams();

    @Operation(summary = "Ver detalle de un equipo propio")
    @GetMapping("/{id}")
    ResponseEntity<TeamResponse> findById(@PathVariable Long id);

    @Operation(summary = "Crear equipo", description = "Maximo 6 Pokemon")
    @PostMapping
    ResponseEntity<TeamResponse> create(@Valid @RequestBody TeamRequest request);

    @Operation(summary = "Actualizar equipo propio")
    @PutMapping("/{id}")
    ResponseEntity<TeamResponse> update(@PathVariable Long id, @Valid @RequestBody TeamRequest request);

    @Operation(summary = "Eliminar equipo propio")
    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable Long id);
}
