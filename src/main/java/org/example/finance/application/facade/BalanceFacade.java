package org.example.finance.application.facade;

import java.util.UUID;

public interface BalanceFacade {
    void recalculateAccount(UUID accountId);

    void recalculateAll();
}
