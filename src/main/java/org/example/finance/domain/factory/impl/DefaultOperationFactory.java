package org.example.finance.domain.factory.impl;

import org.example.finance.domain.factory.OperationFactory;
import org.example.finance.domain.model.Operation;
import org.example.finance.domain.model.OperationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public final class DefaultOperationFactory implements OperationFactory {
    @Override
    public Operation create(
            OperationType type,
            UUID bankAccountId,
            BigDecimal amount,
            LocalDate date,
            String description,
            UUID categoryId
    ) {
        return new Operation(
                UUID.randomUUID(),
                type,
                bankAccountId,
                amount,
                date,
                description,
                categoryId
        );
    }
}
