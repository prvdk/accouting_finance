package org.example.finance.application.importer;

import org.example.finance.application.BalanceService;
import org.example.finance.application.FinanceDataSnapshot;
import org.example.finance.application.io.SnapshotCodec;
import org.example.finance.domain.repository.BankAccountRepository;
import org.example.finance.domain.repository.CategoryRepository;
import org.example.finance.domain.repository.OperationRepository;

import java.io.IOException;
import java.nio.file.Path;

public final class JsonSnapshotImporter extends AbstractSnapshotImporter {
    private final SnapshotCodec snapshotCodec;

    public JsonSnapshotImporter(
            BankAccountRepository bankAccountRepository,
            CategoryRepository categoryRepository,
            OperationRepository operationRepository,
            BalanceService balanceService,
            SnapshotCodec snapshotCodec
    ) {
        super(bankAccountRepository, categoryRepository, operationRepository, balanceService);
        this.snapshotCodec = snapshotCodec;
    }

    @Override
    protected FinanceDataSnapshot readSnapshot(Path path) throws IOException {
        return snapshotCodec.read(path);
    }
}
