package com.bank.mapper;

import com.bank.dto.TransactionResponseDTO;
import com.bank.entity.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransactionMapper {
    @Mapping(source = "account.accountNumber", target = "accountNumber")
    TransactionResponseDTO toResponse(Transaction transaction);
}
