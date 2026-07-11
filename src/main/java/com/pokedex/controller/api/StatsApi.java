package com.pokedex.controller.api;

import com.pokedex.controller.dto.response.StatsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Tag(name = "Stats", description = "Estadisticas de uso: Pokemon mas vistos y mas elegidos en equipos")
@RequestMapping("/v1/stats")
@SecurityRequirement(name = "Bearer Authentication")
public interface StatsApi {

    @Operation(summary = "Pokemon mas consultados")
    @GetMapping("/most-viewed")
    ResponseEntity<List<StatsResponse>> mostViewed(@RequestParam(defaultValue = "10") int limit);

    @Operation(summary = "Pokemon mas elegidos en equipos")
    @GetMapping("/most-picked")
    ResponseEntity<List<StatsResponse>> mostPicked(@RequestParam(defaultValue = "10") int limit);
}
