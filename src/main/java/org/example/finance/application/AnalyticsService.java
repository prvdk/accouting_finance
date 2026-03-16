package org.example.finance.application;

import org.example.finance.domain.model.OperationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public interface AnalyticsService {
    BigDecimal calculateNetFlow(LocalDate fromInclusive, LocalDate toInclusive);

    Map<String, BigDecimal> groupByCategory(LocalDate fromInclusive, LocalDate toInclusive, OperationType type);

    BigDecimal calculateTotalAmountByType(LocalDate fromInclusive, LocalDate toInclusive, OperationType type);
}
