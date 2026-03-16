package org.example.finance.application.facade;

import org.example.finance.domain.model.OperationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public interface AnalyticsFacade {
    BigDecimal calculateNetFlow(LocalDate fromInclusive, LocalDate toInclusive);

    Map<String, BigDecimal> groupByCategory(LocalDate fromInclusive, LocalDate toInclusive, OperationType type);

    BigDecimal calculateTotalAmountByType(LocalDate fromInclusive, LocalDate toInclusive, OperationType type);
}
