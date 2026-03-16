package org.example.finance.application.command.impl;

import org.example.finance.application.command.Command;
import org.example.finance.application.facade.OperationFacade;

import java.util.UUID;

public record DeleteOperationCommand(
        OperationFacade facade,
        UUID operationId
) implements Command<Boolean> {
    @Override
    public String name() {
        return "delete-operation";
    }

    @Override
    public Boolean execute() {
        return facade.delete(operationId);
    }
}
