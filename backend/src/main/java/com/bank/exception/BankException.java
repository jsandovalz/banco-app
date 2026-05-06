package com.bank.exception;

/**
 * Base exception class for all bank-related exceptions.
 *
 */
public abstract class BankException extends RuntimeException {
    protected BankException(String message) {
        super(message);
    }
}
