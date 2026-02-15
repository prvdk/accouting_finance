package org.example.finance.domain.model;

import java.math.BigDecimal;

public enum OperationType {
    INCOME,
    EXPENSE;

    public BigDecimal signedAmount(BigDecimal amount) {
        if (this == INCOME) {
            return amount;
        }
        return amount.negate();
    }
}
