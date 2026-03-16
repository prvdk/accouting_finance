package org.example.finance.application.importer;

import org.example.finance.application.BalanceService;
import org.example.finance.application.FinanceDataSnapshot;
import org.example.finance.domain.repository.BankAccountRepository;
import org.example.finance.domain.repository.CategoryRepository;
import org.example.finance.domain.repository.OperationRepository;

import java.io.IOException;
import java.nio.file.Path;

public abstract class AbstractSnapshotImporter implements SnapshotImporter {
    private final BankAccountRepository bankAccountRepository;
    private final CategoryRepository categoryRepository;
    private final OperationRepository operationRepository;
    private final BalanceService balanceService;

    protected AbstractSnapshotImporter(
            BankAccountRepository bankAccountRepository,
            CategoryRepository categoryRepository,
            OperationRepository operationRepository,
            BalanceService balanceService
    ) {
        this.bankAccountRepository = bankAccountRepository;
        this.categoryRepository = categoryRepository;
        this.operationRepository = operationRepository;
        this.balanceService = balanceService;
    }

    @Override
    public final void importFrom(Path path) throws IOException {
        FinanceDataSnapshot snapshot = readSnapshot(path);

        bankAccountRepository.clear();
        categoryRepository.clear();
        operationRepository.clear();

        bankAccountRepository.saveAll(snapshot.getAccounts());
        categoryRepository.saveAll(snapshot.getCategories());
        operationRepository.saveAll(snapshot.getOperations());

        balanceService.recalculateAll();
    }

    protected abstract FinanceDataSnapshot readSnapshot(Path path) throws IOException;
}
