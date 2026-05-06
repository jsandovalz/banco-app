package com.bank.strategy;

import com.bank.entity.Account;
import com.bank.entity.TransactionType;

import java.math.BigDecimal;

/**
 * Strategy pattern: Each transaction type defines its own algorithm
 * for validating and applying the balance adjustment.
 */
public interface TransactionStrategy {
    TransactionType getType();

    /**
     * Applies the transaction to the account and returns the new balance.
     */
    BigDecimal apply(Account account, BigDecimal amount);
}
