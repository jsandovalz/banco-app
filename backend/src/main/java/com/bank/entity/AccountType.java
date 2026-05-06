package com.bank.entity;

/**
 * Tipos de cuenta soportados. Mantenemos enum para validar
 * el dato a nivel de modelo y evitar strings invalidos.
 */
public enum AccountType {
    AHORRO,
    CORRIENTE
}
