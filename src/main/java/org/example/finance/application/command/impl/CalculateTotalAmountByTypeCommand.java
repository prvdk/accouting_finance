package org.example.finance.application.command.impl;

import org.example.finance.application.command.Command;
import org.example.finance.application.facade.AnalyticsFacade;
import org.example.finance.domain.model.OperationType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CalculateTotalAmountByTypeCommand(
        AnalyticsFacade facade,
        LocalDate fromInclusive,
        LocalDate toInclusive,
        OperationType type
) implements Command<BigDecimal> {
    @Override
    public String name() {
        return "calculate-total-by-type";
    }

    @Override
    public BigDecimal execute() {
        return facade.calculateTotalAmountByType(fromInclusive, toInclusive, type);
    }
}
