package com.pokedex.persistence.adapter;

import com.pokedex.core.exception.BusinessException;
import com.pokedex.core.exception.ResourceNotFoundException;
import com.pokedex.core.model.Pokemon;
import com.pokedex.core.model.PokemonStats;
import com.pokedex.persistence.entity.relational.PokemonEntity;
import com.pokedex.persistence.entity.relational.RegionEntity;
import com.pokedex.persistence.entity.relational.TypeEntity;
import com.pokedex.persistence.mapper.PokemonPersistenceMapper;
import com.pokedex.persistence.repository.relational.PokemonJpaRepository;
import com.pokedex.persistence.repository.relational.PokemonStatsJpaRepository;
import com.pokedex.persistence.repository.relational.RegionJpaRepository;
import com.pokedex.persistence.repository.relational.TypeJpaRepository;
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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PokemonPersistenceAdapterTest {

    @Mock
    private PokemonJpaRepository repository;
    @Mock
    private RegionJpaRepository regionRepository;
    @Mock
    private TypeJpaRepository typeRepository;
    @Mock
    private PokemonStatsJpaRepository statsRepository;
    @Mock
    private PokemonPersistenceMapper mapper;

    @InjectMocks
    private PokemonPersistenceAdapter adapter;

    @Test
    @DisplayName("findById: retorna vacio si el repositorio no encuentra el Pokemon")
    void findById_notFound_returnsEmpty() {
        when(repository.findWithDetailsById(99L)).thenReturn(Optional.empty());

        Optional<Pokemon> result = adapter.findById(99L);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findById: mapea la entidad encontrada al dominio")
    void findById_found_mapsToDomain() {
        PokemonEntity entity = PokemonEntity.builder().id(1L).name("Pikachu").build();
        Pokemon domain = Pokemon.builder().id(1L).name("Pikachu").build();
        when(repository.findWithDetailsById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        Optional<Pokemon> result = adapter.findById(1L);

        assertThat(result).contains(domain);
    }

    @Test
    @DisplayName("findAll: delega y mapea la pagina completa")
    void findAll_delegatesAndMaps() {
        PokemonEntity entity = PokemonEntity.builder().id(1L).name("Pikachu").build();
        Pokemon domain = Pokemon.builder().id(1L).name("Pikachu").build();
        Pageable pageable = Pageable.unpaged();
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDomain(entity)).thenReturn(domain);

        Page<Pokemon> result = adapter.findAll(pageable);

        assertThat(result.getContent()).containsExactly(domain);
    }

    @Test
    @DisplayName("existsByNationalNumber: delega al repositorio")
    void existsByNationalNumber_delegates() {
        when(repository.existsByNationalNumber(25)).thenReturn(true);

        assertThat(adapter.existsByNationalNumber(25)).isTrue();
    }

    @Test
    @DisplayName("deleteById: elimina cuando el Pokemon existe")
    void deleteById_existing_deletes() {
        when(repository.existsById(1L)).thenReturn(true);

        adapter.deleteById(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteById: lanza ResourceNotFoundException si no existe")
    void deleteById_notExisting_throws() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> adapter.deleteById(99L));
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("save: resuelve region y tipos validos, guarda stats y retorna el dominio")
    void save_validData_savesEverything() {
        PokemonStats stats = PokemonStats.builder()
                .hp(35).attack(55).defense(40).specialAttack(50).specialDefense(50).speed(90).build();
        Pokemon input = Pokemon.builder()
                .name("Pikachu").nationalNumber(25).generation(1)
                .regionId(1L).types(List.of("Electric")).stats(stats)
                .build();

        RegionEntity region = RegionEntity.builder().id(1L).name("Kanto").build();
        TypeEntity type = TypeEntity.builder().id(1L).name("Electric").build();
        PokemonEntity savedEntity = PokemonEntity.builder().id(10L).name("Pikachu").build();
        Pokemon mappedDomain = Pokemon.builder().id(10L).name("Pikachu").build();

        when(regionRepository.findById(1L)).thenReturn(Optional.of(region));
        when(typeRepository.findByNameIgnoreCaseIn(List.of("Electric"))).thenReturn(List.of(type));
        when(repository.save(any(PokemonEntity.class))).thenReturn(savedEntity);
        when(repository.getReferenceById(10L)).thenReturn(savedEntity);
        when(mapper.toDomain(savedEntity)).thenReturn(mappedDomain);

        Pokemon result = adapter.save(input);

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getStats()).isEqualTo(stats);
        verify(statsRepository).deleteByPokemon_Id(10L);
        verify(statsRepository).save(any());
    }

    @Test
    @DisplayName("save: con regionId nulo no consulta el repositorio de regiones")
    void save_nullRegionId_skipsRegionLookup() {
        Pokemon input = Pokemon.builder().name("Metapod").generation(1).types(List.of()).build();
        PokemonEntity savedEntity = PokemonEntity.builder().id(20L).name("Metapod").build();
        Pokemon mappedDomain = Pokemon.builder().id(20L).name("Metapod").build();

        when(repository.save(any(PokemonEntity.class))).thenReturn(savedEntity);
        when(mapper.toDomain(savedEntity)).thenReturn(mappedDomain);

        Pokemon result = adapter.save(input);

        assertThat(result.getId()).isEqualTo(20L);
        verify(regionRepository, never()).findById(any());
    }

    @Test
    @DisplayName("save: lanza ResourceNotFoundException si el regionId no existe")
    void save_invalidRegion_throws() {
        Pokemon input = Pokemon.builder().name("Pikachu").regionId(999L).types(List.of()).build();
        when(regionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> adapter.save(input));
    }

    @Test
    @DisplayName("save: lanza BusinessException si algun tipo no existe en el catalogo")
    void save_invalidType_throws() {
        Pokemon input = Pokemon.builder().name("Pikachu").types(List.of("TipoInventado")).build();
        when(typeRepository.findByNameIgnoreCaseIn(List.of("TipoInventado"))).thenReturn(List.of());

        assertThrows(BusinessException.class, () -> adapter.save(input));
    }

    @Test
    @DisplayName("save: con stats nulos no intenta guardar en el repositorio de stats")
    void save_nullStats_doesNotSaveStats() {
        Pokemon input = Pokemon.builder().name("Metapod").types(List.of()).stats(null).build();
        PokemonEntity savedEntity = PokemonEntity.builder().id(30L).name("Metapod").build();
        Pokemon mappedDomain = Pokemon.builder().id(30L).name("Metapod").build();

        when(repository.save(any(PokemonEntity.class))).thenReturn(savedEntity);
        when(mapper.toDomain(savedEntity)).thenReturn(mappedDomain);

        adapter.save(input);

        verify(statsRepository).deleteByPokemon_Id(30L);
        verify(statsRepository, never()).save(any());
    }
}
