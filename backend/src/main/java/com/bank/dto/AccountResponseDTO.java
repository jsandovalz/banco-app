package com.bank.dto;

import com.bank.entity.AccountType;

import java.math.BigDecimal;

public record AccountResponseDTO (
        Long id,
        String accountNumber,
        AccountType accountType,
        BigDecimal initialBalance,
        BigDecimal availableBalance,
        Boolean status,
        String clientId,
        String clientName
){}
