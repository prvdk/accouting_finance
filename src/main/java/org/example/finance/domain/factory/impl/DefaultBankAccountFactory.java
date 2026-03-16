package org.example.finance.domain.factory.impl;

import org.example.finance.domain.factory.BankAccountFactory;
import org.example.finance.domain.model.BankAccount;

import java.math.BigDecimal;
import java.util.UUID;

public final class DefaultBankAccountFactory implements BankAccountFactory {
    @Override
    public BankAccount create(String name, BigDecimal openingBalance) {
        BigDecimal normalizedBalance = openingBalance == null ? BigDecimal.ZERO : openingBalance;
        return new BankAccount(UUID.randomUUID(), name, normalizedBalance);
    }
}
