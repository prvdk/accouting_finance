package org.example.finance.application.impl;

import org.example.finance.application.AnalyticsService;
import org.example.finance.application.DomainException;
import org.example.finance.domain.model.Category;
import org.example.finance.domain.model.Operation;
import org.example.finance.domain.model.OperationType;
import org.example.finance.domain.repository.CategoryRepository;
import org.example.finance.domain.repository.OperationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public final class DefaultAnalyticsService implements AnalyticsService {
    private final OperationRepository operationRepository;
    private final CategoryRepository categoryRepository;

    public DefaultAnalyticsService(OperationRepository operationRepository, CategoryRepository categoryRepository) {
        this.operationRepository = operationRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public BigDecimal calculateNetFlow(LocalDate fromInclusive, LocalDate toInclusive) {
        validatePeriod(fromInclusive, toInclusive);
        return operationRepository.findByDateRange(fromInclusive, toInclusive).stream()
                .map(op -> op.getType().signedAmount(op.getAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public Map<String, BigDecimal> groupByCategory(LocalDate fromInclusive, LocalDate toInclusive, OperationType type) {
        validatePeriod(fromInclusive, toInclusive);

        Map<UUID, Category> categoriesById = categoryRepository.findAll().stream()
                .collect(Collectors.toMap(Category::getId, c -> c));

        Map<String, BigDecimal> grouped = operationRepository.findByDateRange(fromInclusive, toInclusive).stream()
                .filter(op -> op.getType() == type)
                .collect(Collectors.groupingBy(
                        op -> resolveCategoryName(categoriesById, op),
                        Collectors.mapping(Operation::getAmount, Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))
                ));

        return grouped.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (left, right) -> left,
                        LinkedHashMap::new
                ));
    }

    @Override
    public BigDecimal calculateTotalAmountByType(LocalDate fromInclusive, LocalDate toInclusive, OperationType type) {
        validatePeriod(fromInclusive, toInclusive);
        return operationRepository.findByDateRange(fromInclusive, toInclusive).stream()
                .filter(op -> op.getType() == type)
                .map(Operation::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void validatePeriod(LocalDate fromInclusive, LocalDate toInclusive) {
        if (fromInclusive == null || toInclusive == null) {
            throw new DomainException("Period boundaries are required");
        }
        if (fromInclusive.isAfter(toInclusive)) {
            throw new DomainException("Start date must be <= end date");
        }
    }

    private String resolveCategoryName(Map<UUID, Category> categoriesById, Operation operation) {
        Category category = categoriesById.get(operation.getCategoryId());
        if (category == null) {
            return "UNKNOWN";
        }
        return category.getName();
    }
}
