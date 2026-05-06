package com.bank.strategy;

import com.bank.entity.Account;
import com.bank.entity.TransactionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DepositStrategy implements TransactionStrategy{
    @Override
    public TransactionType getType() {
        return TransactionType.DEPOSITO;
    }

    @Override
    public BigDecimal apply(Account account, BigDecimal amount) {
        BigDecimal newBalance = account.getAvailableBalance().add(amount);
        account.setAvailableBalance(newBalance);
        return newBalance;
    }
}
