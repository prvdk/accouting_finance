package org.example.finance.application.impl;

import org.example.finance.application.BalanceService;
import org.example.finance.application.DomainException;
import org.example.finance.application.OperationService;
import org.example.finance.domain.factory.OperationFactory;
import org.example.finance.domain.model.Category;
import org.example.finance.domain.model.Operation;
import org.example.finance.domain.model.OperationType;
import org.example.finance.domain.repository.BankAccountRepository;
import org.example.finance.domain.repository.CategoryRepository;
import org.example.finance.domain.repository.OperationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class DefaultOperationService implements OperationService {
    private final OperationRepository operationRepository;
    private final BankAccountRepository bankAccountRepository;
    private final CategoryRepository categoryRepository;
    private final BalanceService balanceService;
    private final OperationFactory operationFactory;
    private final boolean autoBalanceRecalculation;

    public DefaultOperationService(
            OperationRepository operationRepository,
            BankAccountRepository bankAccountRepository,
            CategoryRepository categoryRepository,
            BalanceService balanceService,
            OperationFactory operationFactory,
            boolean autoBalanceRecalculation
    ) {
        this.operationRepository = operationRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.categoryRepository = categoryRepository;
        this.balanceService = balanceService;
        this.operationFactory = operationFactory;
        this.autoBalanceRecalculation = autoBalanceRecalculation;
    }

    @Override
    public Operation create(
            OperationType type,
            UUID bankAccountId,
            BigDecimal amount,
            LocalDate date,
            String description,
            UUID categoryId
    ) {
        validateReferences(type, bankAccountId, categoryId);

        Operation created = operationFactory.create(type, bankAccountId, amount, date, description, categoryId);
        operationRepository.save(created);

        if (autoBalanceRecalculation) {
            balanceService.apply(created);
        }
        return created;
    }

    @Override
    public Operation update(
            UUID operationId,
            OperationType type,
            UUID bankAccountId,
            BigDecimal amount,
            LocalDate date,
            String description,
            UUID categoryId
    ) {
        Operation existing = getById(operationId);
        validateReferences(type, bankAccountId, categoryId);

        Operation updated = new Operation(
                existing.getId(),
                type,
                bankAccountId,
                amount,
                date,
                description,
                categoryId
        );

        operationRepository.save(updated);

        if (autoBalanceRecalculation) {
            balanceService.recalculateAccount(existing.getBankAccountId());
            if (!existing.getBankAccountId().equals(updated.getBankAccountId())) {
                balanceService.recalculateAccount(updated.getBankAccountId());
            }
        }
        return updated;
    }

    @Override
    public boolean delete(UUID operationId) {
        Operation existing = getById(operationId);
        boolean removed = operationRepository.deleteById(operationId);

        if (removed && autoBalanceRecalculation) {
            balanceService.rollback(existing);
        }
        return removed;
    }

    @Override
    public Operation getById(UUID operationId) {
        return operationRepository.findById(operationId)
                .orElseThrow(() -> new DomainException("Operation not found: " + operationId));
    }

    @Override
    public List<Operation> getAll() {
        return operationRepository.findAll();
    }

    @Override
    public List<Operation> getByPeriod(LocalDate fromInclusive, LocalDate toInclusive) {
        if (fromInclusive.isAfter(toInclusive)) {
            throw new DomainException("Start date must be <= end date");
        }
        return operationRepository.findByDateRange(fromInclusive, toInclusive);
    }

    private void validateReferences(OperationType type, UUID bankAccountId, UUID categoryId) {
        if (bankAccountRepository.findById(bankAccountId).isEmpty()) {
            throw new DomainException("Account not found: " + bankAccountId);
        }

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new DomainException("Category not found: " + categoryId));

        if (category.getType() != type) {
            throw new DomainException("Operation type does not match category type");
        }
    }
}
