package org.example.finance.domain.factory;

import org.example.finance.domain.model.BankAccount;

import java.math.BigDecimal;

public interface BankAccountFactory {
    BankAccount create(String name, BigDecimal openingBalance);
}
