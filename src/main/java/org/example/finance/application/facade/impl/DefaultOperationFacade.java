package org.example.finance.application.facade.impl;

import org.example.finance.application.OperationService;
import org.example.finance.application.facade.OperationFacade;
import org.example.finance.domain.model.Operation;
import org.example.finance.domain.model.OperationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class DefaultOperationFacade implements OperationFacade {
    private final OperationService operationService;

    public DefaultOperationFacade(OperationService operationService) {
        this.operationService = operationService;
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
        return operationService.create(type, bankAccountId, amount, date, description, categoryId);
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
        return operationService.update(operationId, type, bankAccountId, amount, date, description, categoryId);
    }

    @Override
    public boolean delete(UUID operationId) {
        return operationService.delete(operationId);
    }

    @Override
    public Operation getById(UUID operationId) {
        return operationService.getById(operationId);
    }

    @Override
    public List<Operation> getAll() {
        return operationService.getAll();
    }

    @Override
    public List<Operation> getByPeriod(LocalDate fromInclusive, LocalDate toInclusive) {
        return operationService.getByPeriod(fromInclusive, toInclusive);
    }
}
