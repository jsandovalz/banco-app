package com.bank.strategy;

import com.bank.config.BankProperties;
import com.bank.entity.Account;
import com.bank.entity.TransactionType;
import com.bank.exception.BalanceNotFoundException;
import com.bank.exception.DailyLimitExceededException;
import com.bank.repository.TransactionRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class WithdrawStrategy implements TransactionStrategy{
    private final BankProperties bankProperties;
    private final TransactionRepository transactionRepository;

    public WithdrawStrategy(BankProperties bankProperties, TransactionRepository transactionRepository) {
        this.bankProperties = bankProperties;
        this.transactionRepository = transactionRepository;
    }

    @Override
    public TransactionType getType() {
        return TransactionType.RETIRO;
    }

    @Override
    public BigDecimal apply(Account account, BigDecimal amount) {
        BigDecimal balance = account.getAvailableBalance();
        if(balance.compareTo(BigDecimal.ZERO) == 0 || balance.compareTo(amount) < 0) {
            throw new BalanceNotFoundException();
        }
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();

        BigDecimal withdrawnToday = transactionRepository.sumDailyTransactions(
                account.getAccountNumber(), TransactionType.RETIRO, startOfDay, endOfDay);

        if(withdrawnToday == null) {
            withdrawnToday = BigDecimal.ZERO;
        }
        if(withdrawnToday.add(amount).compareTo(bankProperties.dailyLimit()) > 0) {
            throw new DailyLimitExceededException();
        }

        BigDecimal newBalance = balance.subtract(amount);
        account.setAvailableBalance(newBalance);
        return newBalance;
    }
}
