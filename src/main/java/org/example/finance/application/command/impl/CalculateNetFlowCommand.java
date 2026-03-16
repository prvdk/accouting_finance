package org.example.finance.application.command.impl;

import org.example.finance.application.command.Command;
import org.example.finance.application.facade.AnalyticsFacade;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CalculateNetFlowCommand(
        AnalyticsFacade facade,
        LocalDate fromInclusive,
        LocalDate toInclusive
) implements Command<BigDecimal> {
    @Override
    public String name() {
        return "calculate-net-flow";
    }

    @Override
    public BigDecimal execute() {
        return facade.calculateNetFlow(fromInclusive, toInclusive);
    }
}
