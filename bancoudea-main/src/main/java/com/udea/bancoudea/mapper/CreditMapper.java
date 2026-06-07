package com.udea.bancoudea.mapper;

import com.udea.bancoudea.DTO.CreditDTO;
import com.udea.bancoudea.entity.Credit;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface CreditMapper {
    CreditMapper INSTANCE = Mappers.getMapper(CreditMapper.class);

    @Mapping(source = "customer.accountNumber", target = "accountNumber")
    @Mapping(source = "customer.firstName", target = "customerFirstName")
    @Mapping(source = "customer.lastName", target = "customerLastName")
    CreditDTO toDTO(Credit credit);
}
