package org.example.finance.domain.factory;

import org.example.finance.domain.model.Operation;
import org.example.finance.domain.model.OperationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface OperationFactory {
    Operation create(
            OperationType type,
            UUID bankAccountId,
            BigDecimal amount,
            LocalDate date,
            String description,
            UUID categoryId
    );
}
