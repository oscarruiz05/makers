package com.example.makers_api.infrastructure.persistence.mappers;

import com.example.makers_api.domain.model.Credit;
import com.example.makers_api.infrastructure.persistence.entities.CreditEntity;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CreditMapper {
    Credit toDomain(CreditEntity creditEntity);
    List<Credit> toDomainList(List<CreditEntity> creditEntities);

    @InheritInverseConfiguration
    CreditEntity toEntity(Credit credit);
}
