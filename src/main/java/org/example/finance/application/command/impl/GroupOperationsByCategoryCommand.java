package org.example.finance.application.command.impl;

import org.example.finance.application.command.Command;
import org.example.finance.application.facade.AnalyticsFacade;
import org.example.finance.domain.model.OperationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record GroupOperationsByCategoryCommand(
        AnalyticsFacade facade,
        LocalDate fromInclusive,
        LocalDate toInclusive,
        OperationType type
) implements Command<Map<String, BigDecimal>> {
    @Override
    public String name() {
        return "group-by-category";
    }

    @Override
    public Map<String, BigDecimal> execute() {
        return facade.groupByCategory(fromInclusive, toInclusive, type);
    }
}
