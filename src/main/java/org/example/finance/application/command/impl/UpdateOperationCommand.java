package org.example.finance.application.command.impl;

import org.example.finance.application.command.Command;
import org.example.finance.application.facade.OperationFacade;
import org.example.finance.domain.model.Operation;
import org.example.finance.domain.model.OperationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record UpdateOperationCommand(
        OperationFacade facade,
        UUID operationId,
        OperationType type,
        UUID accountId,
        BigDecimal amount,
        LocalDate date,
        String description,
        UUID categoryId
) implements Command<Operation> {
    @Override
    public String name() {
        return "update-operation";
    }

    @Override
    public Operation execute() {
        return facade.update(operationId, type, accountId, amount, date, description, categoryId);
    }
}
