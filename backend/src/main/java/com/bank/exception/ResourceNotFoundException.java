package com.bank.exception;

import jakarta.validation.constraints.NotBlank;

public class ResourceNotFoundException extends BankException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
