package org.example.finance;

import org.example.finance.application.AnalyticsService;
import org.example.finance.application.impl.DefaultAnalyticsService;
import org.example.finance.domain.model.Category;
import org.example.finance.domain.model.Operation;
import org.example.finance.domain.model.OperationType;
import org.example.finance.domain.repository.CategoryRepository;
import org.example.finance.domain.repository.OperationRepository;
import org.example.finance.infrastructure.repository.InMemoryCategoryRepository;
import org.example.finance.infrastructure.repository.InMemoryOperationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DefaultAnalyticsServiceTest {
    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        OperationRepository operationRepository = new InMemoryOperationRepository();
        analyticsService = new DefaultAnalyticsService(operationRepository, categoryRepository);

        UUID accountId = UUID.randomUUID();

        Category salary = new Category(UUID.randomUUID(), OperationType.INCOME, "Salary");
        Category cafe = new Category(UUID.randomUUID(), OperationType.EXPENSE, "Cafe");
        Category health = new Category(UUID.randomUUID(), OperationType.EXPENSE, "Health");

        categoryRepository.save(salary);
        categoryRepository.save(cafe);
        categoryRepository.save(health);

        operationRepository.save(new Operation(
                UUID.randomUUID(),
                OperationType.INCOME,
                accountId,
                new BigDecimal("5000"),
                LocalDate.of(2026, 2, 1),
                null,
                salary.getId()
        ));
        operationRepository.save(new Operation(
                UUID.randomUUID(),
                OperationType.EXPENSE,
                accountId,
                new BigDecimal("1500"),
                LocalDate.of(2026, 2, 2),
                null,
                cafe.getId()
        ));
        operationRepository.save(new Operation(
                UUID.randomUUID(),
                OperationType.EXPENSE,
                accountId,
                new BigDecimal("700"),
                LocalDate.of(2026, 2, 3),
                null,
                health.getId()
        ));
    }

    @Test
    void shouldCalculateNetFlowAndGroupExpenses() {
        BigDecimal net = analyticsService.calculateNetFlow(
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 2, 28)
        );

        assertEquals(0, net.compareTo(new BigDecimal("2800")));

        Map<String, BigDecimal> grouped = analyticsService.groupByCategory(
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 2, 28),
                OperationType.EXPENSE
        );

        assertEquals(2, grouped.size());
        assertEquals(0, grouped.get("Cafe").compareTo(new BigDecimal("1500")));
        assertEquals(0, grouped.get("Health").compareTo(new BigDecimal("700")));

        BigDecimal totalIncome = analyticsService.calculateTotalAmountByType(
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 2, 28),
                OperationType.INCOME
        );

        assertEquals(0, totalIncome.compareTo(new BigDecimal("5000")));
    }
}
