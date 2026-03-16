package org.example.finance.application.facade;

import org.example.finance.domain.model.Operation;
import org.example.finance.domain.model.OperationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface OperationFacade {
    Operation create(
            OperationType type,
            UUID bankAccountId,
            BigDecimal amount,
            LocalDate date,
            String description,
            UUID categoryId
    );

    Operation update(
            UUID operationId,
            OperationType type,
            UUID bankAccountId,
            BigDecimal amount,
            LocalDate date,
            String description,
            UUID categoryId
    );

    boolean delete(UUID operationId);

    Operation getById(UUID operationId);

    List<Operation> getAll();

    List<Operation> getByPeriod(LocalDate fromInclusive, LocalDate toInclusive);
}
