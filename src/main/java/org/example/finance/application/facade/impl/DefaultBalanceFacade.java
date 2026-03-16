package org.example.finance.application.facade.impl;

import org.example.finance.application.BalanceService;
import org.example.finance.application.facade.BalanceFacade;

import java.util.UUID;

public final class DefaultBalanceFacade implements BalanceFacade {
    private final BalanceService balanceService;

    public DefaultBalanceFacade(BalanceService balanceService) {
        this.balanceService = balanceService;
    }

    @Override
    public void recalculateAccount(UUID accountId) {
        balanceService.recalculateAccount(accountId);
    }

    @Override
    public void recalculateAll() {
        balanceService.recalculateAll();
    }
}
