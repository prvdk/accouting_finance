package org.example.finance.application.command.impl;

import org.example.finance.application.command.Command;
import org.example.finance.application.facade.BankAccountFacade;
import org.example.finance.domain.model.BankAccount;

import java.math.BigDecimal;

public record CreateBankAccountCommand(
        BankAccountFacade facade,
        String name,
        BigDecimal openingBalance
) implements Command<BankAccount> {
    @Override
    public String name() {
        return "create-account";
    }

    @Override
    public BankAccount execute() {
        return facade.create(name, openingBalance);
    }
}
