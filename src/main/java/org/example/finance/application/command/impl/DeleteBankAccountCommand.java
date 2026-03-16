package org.example.finance.application.command.impl;

import org.example.finance.application.command.Command;
import org.example.finance.application.facade.BankAccountFacade;

import java.util.UUID;

public record DeleteBankAccountCommand(
        BankAccountFacade facade,
        UUID accountId
) implements Command<Boolean> {
    @Override
    public String name() {
        return "delete-account";
    }

    @Override
    public Boolean execute() {
        return facade.delete(accountId);
    }
}
