package org.example.finance.application.facade.impl;

import org.example.finance.application.BankAccountService;
import org.example.finance.application.facade.BankAccountFacade;
import org.example.finance.domain.model.BankAccount;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public final class DefaultBankAccountFacade implements BankAccountFacade {
    private final BankAccountService bankAccountService;

    public DefaultBankAccountFacade(BankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    @Override
    public BankAccount create(String name, BigDecimal openingBalance) {
        return bankAccountService.create(name, openingBalance);
    }

    @Override
    public BankAccount rename(UUID accountId, String newName) {
        return bankAccountService.rename(accountId, newName);
    }

    @Override
    public boolean delete(UUID accountId) {
        return bankAccountService.delete(accountId);
    }

    @Override
    public BankAccount getById(UUID accountId) {
        return bankAccountService.getById(accountId);
    }

    @Override
    public List<BankAccount> getAll() {
        return bankAccountService.getAll();
    }
}
