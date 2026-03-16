package org.example.finance.application.command.impl;

import org.example.finance.application.command.Command;
import org.example.finance.application.facade.BankAccountFacade;
import org.example.finance.domain.model.BankAccount;

import java.util.UUID;

public record RenameBankAccountCommand(
        BankAccountFacade facade,
        UUID accountId,
        String newName
) implements Command<BankAccount> {
    @Override
    public String name() {
        return "rename-account";
    }

    @Override
    public BankAccount execute() {
        return facade.rename(accountId, newName);
    }
}
