package com.bank.exception;

public class DuplicateResourceException extends BankException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
