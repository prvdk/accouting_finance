package org.example.finance.application.impl;

import org.example.finance.application.BankAccountService;
import org.example.finance.application.DomainException;
import org.example.finance.domain.factory.BankAccountFactory;
import org.example.finance.domain.model.BankAccount;
import org.example.finance.domain.repository.BankAccountRepository;
import org.example.finance.domain.repository.OperationRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public final class DefaultBankAccountService implements BankAccountService {
    private final BankAccountRepository bankAccountRepository;
    private final OperationRepository operationRepository;
    private final BankAccountFactory bankAccountFactory;

    public DefaultBankAccountService(
            BankAccountRepository bankAccountRepository,
            OperationRepository operationRepository,
            BankAccountFactory bankAccountFactory
    ) {
        this.bankAccountRepository = bankAccountRepository;
        this.operationRepository = operationRepository;
        this.bankAccountFactory = bankAccountFactory;
    }

    @Override
    public BankAccount create(String name, BigDecimal initialBalance) {
        BankAccount account = bankAccountFactory.create(name, initialBalance);
        return bankAccountRepository.save(account);
    }

    @Override
    public BankAccount rename(UUID accountId, String newName) {
        BankAccount existing = getById(accountId);
        return bankAccountRepository.save(existing.rename(newName));
    }

    @Override
    public boolean delete(UUID accountId) {
        boolean hasOperations = operationRepository.findAll().stream()
                .anyMatch(operation -> operation.getBankAccountId().equals(accountId));
        if (hasOperations) {
            throw new DomainException("Cannot delete account with linked operations: " + accountId);
        }
        return bankAccountRepository.deleteById(accountId);
    }

    @Override
    public List<BankAccount> getAll() {
        return bankAccountRepository.findAll();
    }

    @Override
    public BankAccount getById(UUID accountId) {
        return bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new DomainException("Account not found: " + accountId));
    }
}
