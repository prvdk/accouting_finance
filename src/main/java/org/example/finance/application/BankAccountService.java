package org.example.finance.application;

import org.example.finance.domain.model.BankAccount;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface BankAccountService {
    BankAccount create(String name, BigDecimal initialBalance);

    BankAccount rename(UUID accountId, String newName);

    boolean delete(UUID accountId);

    List<BankAccount> getAll();

    BankAccount getById(UUID accountId);
}
