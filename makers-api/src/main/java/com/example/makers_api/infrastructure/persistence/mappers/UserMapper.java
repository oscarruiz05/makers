package com.example.makers_api.infrastructure.persistence.mappers;

import com.example.makers_api.domain.model.User;
import com.example.makers_api.infrastructure.persistence.entities.UserEntity;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toDomain(UserEntity user);
    List<User> toDomainList(List<UserEntity> users);

    @InheritInverseConfiguration
    UserEntity toEntity(User user);
}
