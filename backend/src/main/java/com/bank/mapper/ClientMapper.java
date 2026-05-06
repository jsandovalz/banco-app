package com.bank.mapper;

import com.bank.dto.ClientRequestDTO;
import com.bank.dto.ClientResponseDTO;
import com.bank.entity.Client;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ClientMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "accounts", ignore = true)
    Client toEntity(ClientRequestDTO dto);

    ClientResponseDTO toResponse(Client client);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "accounts", ignore = true)
    void updateEntity(ClientRequestDTO dto, @MappingTarget Client client);
}
