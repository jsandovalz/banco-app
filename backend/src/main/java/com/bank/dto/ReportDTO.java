package com.bank.dto;

import com.bank.entity.AccountType;
import com.bank.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Account statement. It includes customer information,
 * their accounts, and the transactions associated with those accounts.
 */
public class ReportDTO {

    public record TransactionDetail(
            LocalDateTime date,
            String client,
            String accountNumber,
            AccountType accountType,
            BigDecimal initialBalance,
            Boolean status,
            TransactionType transactionType,
            BigDecimal amount,
            BigDecimal balance
    ) { }

    public record Resume(
            String client,
            LocalDate from,
            LocalDate to,
            BigDecimal totalCredits,
            BigDecimal totalDebits,
            List<TransactionDetail> transactions
    ) { }

    public record StatusAcountResponse(
            Resume report,
            String pdfBase64
    ){}
}