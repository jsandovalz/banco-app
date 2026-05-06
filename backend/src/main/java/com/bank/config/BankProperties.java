package com.bank.config;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
@Validated
@ConfigurationProperties(prefix = "bank.withdraw")
public record BankProperties(@NotNull BigDecimal dailyLimit) {}
