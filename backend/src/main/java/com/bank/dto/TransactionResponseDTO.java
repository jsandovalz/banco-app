package com.bank.dto;

import com.bank.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponseDTO(
        Long id,
        LocalDateTime date,
        TransactionType transactionType,
        BigDecimal amount,
        BigDecimal balance,
        String accountNumber
) {}
