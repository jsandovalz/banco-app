package com.bank.mapper;

import com.bank.dto.AccountResponseDTO;
import com.bank.entity.Account;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AccountMapper {
    @Mapping(source = "client.clientId", target = "clientId")
    @Mapping(source = "client.name", target = "clientName")
    AccountResponseDTO toResponse(Account account);
}
