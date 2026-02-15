package org.example.finance.application;

import org.example.finance.domain.model.Operation;

import java.util.UUID;

public interface BalanceService {
    void apply(Operation operation);

    void rollback(Operation operation);

    void recalculateAccount(UUID accountId);

    void recalculateAll();
}
