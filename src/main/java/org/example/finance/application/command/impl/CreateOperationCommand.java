package org.example.finance.application.command.impl;

import org.example.finance.application.command.Command;
import org.example.finance.application.facade.OperationFacade;
import org.example.finance.domain.model.Operation;
import org.example.finance.domain.model.OperationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateOperationCommand(
        OperationFacade facade,
        OperationType type,
        UUID accountId,
        BigDecimal amount,
        LocalDate date,
        String description,
        UUID categoryId
) implements Command<Operation> {
    @Override
    public String name() {
        return "create-operation";
    }

    @Override
    public Operation execute() {
        return facade.create(type, accountId, amount, date, description, categoryId);
    }
}
