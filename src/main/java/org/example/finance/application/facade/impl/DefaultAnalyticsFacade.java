package org.example.finance.application.facade.impl;

import org.example.finance.application.AnalyticsService;
import org.example.finance.application.facade.AnalyticsFacade;
import org.example.finance.domain.model.OperationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public final class DefaultAnalyticsFacade implements AnalyticsFacade {
    private final AnalyticsService analyticsService;

    public DefaultAnalyticsFacade(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @Override
    public BigDecimal calculateNetFlow(LocalDate fromInclusive, LocalDate toInclusive) {
        return analyticsService.calculateNetFlow(fromInclusive, toInclusive);
    }

    @Override
    public Map<String, BigDecimal> groupByCategory(LocalDate fromInclusive, LocalDate toInclusive, OperationType type) {
        return analyticsService.groupByCategory(fromInclusive, toInclusive, type);
    }

    @Override
    public BigDecimal calculateTotalAmountByType(LocalDate fromInclusive, LocalDate toInclusive, OperationType type) {
        return analyticsService.calculateTotalAmountByType(fromInclusive, toInclusive, type);
    }
}
