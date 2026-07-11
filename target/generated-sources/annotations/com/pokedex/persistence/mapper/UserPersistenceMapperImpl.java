package com.pokedex.persistence.mapper;

import com.pokedex.core.model.User;
import com.pokedex.persistence.entity.relational.UserEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-10T21:14:40-0500",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class UserPersistenceMapperImpl implements UserPersistenceMapper {

    @Override
    public User toDomain(UserEntity entity) {
        if ( entity == null ) {
            return null;
        }

        User.UserBuilder user = User.builder();

        user.id( entity.getId() );
        user.email( entity.getEmail() );
        user.username( entity.getUsername() );
        user.passwordHash( entity.getPasswordHash() );
        user.role( entity.getRole() );
        user.enabled( entity.isEnabled() );

        return user.build();
    }

    @Override
    public UserEntity toEntity(User user) {
        if ( user == null ) {
            return null;
        }

        UserEntity.UserEntityBuilder userEntity = UserEntity.builder();

        userEntity.id( user.getId() );
        userEntity.email( user.getEmail() );
        userEntity.username( user.getUsername() );
        userEntity.passwordHash( user.getPasswordHash() );
        userEntity.role( user.getRole() );
        userEntity.enabled( user.isEnabled() );

        return userEntity.build();
    }
}
