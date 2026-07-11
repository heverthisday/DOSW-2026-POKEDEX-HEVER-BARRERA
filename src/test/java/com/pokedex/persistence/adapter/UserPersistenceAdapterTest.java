package com.pokedex.persistence.adapter;

import com.pokedex.core.model.Role;
import com.pokedex.core.model.User;
import com.pokedex.persistence.entity.relational.UserEntity;
import com.pokedex.persistence.mapper.UserPersistenceMapper;
import com.pokedex.persistence.repository.relational.UserJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserPersistenceAdapterTest {

    @Mock
    private UserJpaRepository repository;
    @Mock
    private UserPersistenceMapper mapper;

    @InjectMocks
    private UserPersistenceAdapter adapter;

    @Test
    @DisplayName("findByEmail: mapea la entidad encontrada al dominio")
    void findByEmail_found_mapsToDomain() {
        UserEntity entity = UserEntity.builder().id(1L).email("ash@pokedex.com").build();
        User domain = User.builder().id(1L).email("ash@pokedex.com").role(Role.TRAINER).build();
        when(repository.findByEmail("ash@pokedex.com")).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        Optional<User> result = adapter.findByEmail("ash@pokedex.com");

        assertThat(result).contains(domain);
    }

    @Test
    @DisplayName("existsByEmail: delega al repositorio")
    void existsByEmail_delegates() {
        when(repository.existsByEmail("ash@pokedex.com")).thenReturn(true);

        assertThat(adapter.existsByEmail("ash@pokedex.com")).isTrue();
    }

    @Test
    @DisplayName("save: mapea, guarda y remapea al dominio")
    void save_mapsAndSaves() {
        User input = User.builder().email("ash@pokedex.com").role(Role.TRAINER).build();
        UserEntity entityToSave = UserEntity.builder().email("ash@pokedex.com").build();
        UserEntity savedEntity = UserEntity.builder().id(1L).email("ash@pokedex.com").build();
        User savedDomain = User.builder().id(1L).email("ash@pokedex.com").role(Role.TRAINER).build();

        when(mapper.toEntity(input)).thenReturn(entityToSave);
        when(repository.save(entityToSave)).thenReturn(savedEntity);
        when(mapper.toDomain(savedEntity)).thenReturn(savedDomain);

        User result = adapter.save(input);

        assertThat(result.getId()).isEqualTo(1L);
    }
}
