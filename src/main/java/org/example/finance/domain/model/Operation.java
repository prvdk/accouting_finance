package org.example.finance.domain.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public final class Operation {
    private final UUID id;
    private final OperationType type;
    private final UUID bankAccountId;
    private final BigDecimal amount;
    private final LocalDate date;
    private final String description;
    private final UUID categoryId;

    @JsonCreator
    public Operation(
            @JsonProperty("id") UUID id,
            @JsonProperty("type") OperationType type,
            @JsonProperty("bankAccountId") UUID bankAccountId,
            @JsonProperty("amount") BigDecimal amount,
            @JsonProperty("date") LocalDate date,
            @JsonProperty("description") String description,
            @JsonProperty("categoryId") UUID categoryId
    ) {
        this.id = Objects.requireNonNull(id, "id is required");
        this.type = Objects.requireNonNull(type, "type is required");
        this.bankAccountId = Objects.requireNonNull(bankAccountId, "bankAccountId is required");
        this.amount = validateAmount(amount);
        this.date = Objects.requireNonNull(date, "date is required");
        this.description = normalizeDescription(description);
        this.categoryId = Objects.requireNonNull(categoryId, "categoryId is required");
    }

    public UUID getId() {
        return id;
    }

    public OperationType getType() {
        return type;
    }

    public UUID getBankAccountId() {
        return bankAccountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    private static BigDecimal validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Operation amount must be greater than zero");
        }
        return amount;
    }

    private static String normalizeDescription(String description) {
        if (description == null || description.isBlank()) {
            return null;
        }
        return description;
    }
}
