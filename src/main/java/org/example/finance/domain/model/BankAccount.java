package org.example.finance.domain.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public final class BankAccount {
    private final UUID id;
    private final String name;
    private final BigDecimal openingBalance;
    private final BigDecimal balance;

    public BankAccount(
            UUID id,
            String name,
            BigDecimal balance
    ) {
        this(id, name, balance, balance);
    }

    @JsonCreator
    public BankAccount(
            @JsonProperty("id") UUID id,
            @JsonProperty("name") String name,
            @JsonProperty("openingBalance") BigDecimal openingBalance,
            @JsonProperty("balance") BigDecimal balance
    ) {
        this.id = Objects.requireNonNull(id, "id is required");
        this.name = validateName(name);
        this.openingBalance = normalizeOpeningBalance(openingBalance, balance);
        this.balance = validateBalance(balance);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getOpeningBalance() {
        return openingBalance;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public BankAccount rename(String newName) {
        return new BankAccount(id, newName, openingBalance, balance);
    }

    public BankAccount withBalance(BigDecimal newBalance) {
        return new BankAccount(id, name, openingBalance, newBalance);
    }

    public BankAccount adjustBalance(BigDecimal delta) {
        return new BankAccount(id, name, openingBalance, balance.add(Objects.requireNonNull(delta, "delta is required")));
    }

    private static String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Account name must not be blank");
        }
        return name;
    }

    private static BigDecimal validateBalance(BigDecimal balance) {
        if (balance == null) {
            throw new IllegalArgumentException("Balance is required");
        }
        return balance;
    }

    private static BigDecimal normalizeOpeningBalance(BigDecimal openingBalance, BigDecimal balance) {
        if (openingBalance != null) {
            return openingBalance;
        }
        if (balance != null) {
            return balance;
        }
        throw new IllegalArgumentException("Opening balance is required");
    }
}
