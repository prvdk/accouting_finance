package org.example.finance.application.command.impl;

import org.example.finance.application.command.Command;
import org.example.finance.application.facade.BalanceFacade;

public record RecalculateAllBalancesCommand(
        BalanceFacade facade
) implements Command<Void> {
    @Override
    public String name() {
        return "recalculate-balances";
    }

    @Override
    public Void execute() {
        facade.recalculateAll();
        return null;
    }
}
