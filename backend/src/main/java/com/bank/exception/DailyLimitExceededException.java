package com.bank.exception;

public class DailyLimitExceededException extends BankException {
    public DailyLimitExceededException() {
        super("Cupo diario Excedido");
    }
}
