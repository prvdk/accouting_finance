package org.example.finance.application.facade;

import org.example.finance.domain.model.BankAccount;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface BankAccountFacade {
    BankAccount create(String name, BigDecimal openingBalance);

    BankAccount rename(UUID accountId, String newName);

    boolean delete(UUID accountId);

    BankAccount getById(UUID accountId);

    List<BankAccount> getAll();
}
