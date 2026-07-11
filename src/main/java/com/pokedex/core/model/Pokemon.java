package com.pokedex.core.model;

import lombok.Builder;
import lombok.Value;

import java.util.List;

/**
 * Entidad de negocio Pokemon. POJO inmutable, sin anotaciones de persistencia.
 * La capa core no conoce JPA ni MongoDB.
 */
@Value
@Builder(toBuilder = true)
public class Pokemon {

    Long id;
    Integer nationalNumber;
    String name;
    String description;
    String imageUrl;
    List<String> types;
    String region;      // nombre de la region (lectura)
    Long regionId;      // id de la region (escritura, se resuelve en el adapter)
    Integer generation;
    Boolean hasMega;
    PokemonStats stats;
}
