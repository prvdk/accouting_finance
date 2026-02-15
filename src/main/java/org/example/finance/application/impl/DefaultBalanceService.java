package org.example.finance.application.impl;

import org.example.finance.application.BalanceService;
import org.example.finance.application.DomainException;
import org.example.finance.domain.model.BankAccount;
import org.example.finance.domain.model.Operation;
import org.example.finance.domain.repository.BankAccountRepository;
import org.example.finance.domain.repository.OperationRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public final class DefaultBalanceService implements BalanceService {
    private final BankAccountRepository bankAccountRepository;
    private final OperationRepository operationRepository;

    public DefaultBalanceService(
            BankAccountRepository bankAccountRepository,
            OperationRepository operationRepository
    ) {
        this.bankAccountRepository = bankAccountRepository;
        this.operationRepository = operationRepository;
    }

    @Override
    public void apply(Operation operation) {
        BankAccount account = getAccount(operation.getBankAccountId());
        BigDecimal delta = operation.getType().signedAmount(operation.getAmount());
        bankAccountRepository.save(account.adjustBalance(delta));
    }

    @Override
    public void rollback(Operation operation) {
        BankAccount account = getAccount(operation.getBankAccountId());
        BigDecimal delta = operation.getType().signedAmount(operation.getAmount()).negate();
        bankAccountRepository.save(account.adjustBalance(delta));
    }

    @Override
    public void recalculateAccount(UUID accountId) {
        BankAccount account = getAccount(accountId);
        BigDecimal operationsTotal = operationRepository.findAll().stream()
                .filter(op -> op.getBankAccountId().equals(accountId))
                .map(op -> op.getType().signedAmount(op.getAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal recalculated = account.getOpeningBalance().add(operationsTotal);

        bankAccountRepository.save(account.withBalance(recalculated));
    }

    @Override
    public void recalculateAll() {
        List<BankAccount> accounts = bankAccountRepository.findAll();
        for (BankAccount account : accounts) {
            recalculateAccount(account.getId());
        }
    }

    private BankAccount getAccount(UUID accountId) {
        return bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new DomainException("Account not found: " + accountId));
    }
}
