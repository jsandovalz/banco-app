package com.bank.exception;

public class BalanceNotFoundException extends BankException {
    public BalanceNotFoundException() {
        super("Saldo no disponible");
    }
}
