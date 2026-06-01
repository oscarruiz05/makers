package com.example.makers_api.infrastructure.persistence.mappers;

import com.example.makers_api.domain.model.Credit;
import com.example.makers_api.infrastructure.persistence.entities.CreditEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CreditMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userEmail", source = "user.email")
    Credit toDomain(CreditEntity creditEntity);

    List<Credit> toDomainList(List<CreditEntity> creditEntities);
}
