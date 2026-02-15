package org.example.finance.application.impl;

import org.example.finance.application.BalanceService;
import org.example.finance.application.DataExchangeService;
import org.example.finance.application.DataFormat;
import org.example.finance.application.FinanceDataSnapshot;
import org.example.finance.application.io.SnapshotCodec;
import org.example.finance.domain.repository.BankAccountRepository;
import org.example.finance.domain.repository.CategoryRepository;
import org.example.finance.domain.repository.OperationRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class DefaultDataExchangeService implements DataExchangeService {
    private final BankAccountRepository bankAccountRepository;
    private final CategoryRepository categoryRepository;
    private final OperationRepository operationRepository;
    private final BalanceService balanceService;
    private final Map<DataFormat, SnapshotCodec> codecs;

    public DefaultDataExchangeService(
            BankAccountRepository bankAccountRepository,
            CategoryRepository categoryRepository,
            OperationRepository operationRepository,
            BalanceService balanceService,
            Map<DataFormat, SnapshotCodec> codecs
    ) {
        this.bankAccountRepository = bankAccountRepository;
        this.categoryRepository = categoryRepository;
        this.operationRepository = operationRepository;
        this.balanceService = balanceService;
        this.codecs = codecs;
    }

    @Override
    public void exportData(DataFormat format, Path path) throws IOException {
        SnapshotCodec codec = requireCodec(format);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        FinanceDataSnapshot snapshot = new FinanceDataSnapshot(
                bankAccountRepository.findAll(),
                categoryRepository.findAll(),
                operationRepository.findAll()
        );
        codec.write(snapshot, path);
    }

    @Override
    public void importData(DataFormat format, Path path) throws IOException {
        SnapshotCodec codec = requireCodec(format);
        FinanceDataSnapshot snapshot = codec.read(path);

        bankAccountRepository.clear();
        categoryRepository.clear();
        operationRepository.clear();

        bankAccountRepository.saveAll(snapshot.getAccounts());
        categoryRepository.saveAll(snapshot.getCategories());
        operationRepository.saveAll(snapshot.getOperations());

        balanceService.recalculateAll();
    }

    private SnapshotCodec requireCodec(DataFormat format) {
        SnapshotCodec codec = codecs.get(format);
        if (codec == null) {
            throw new IllegalArgumentException("No codec configured for format: " + format);
        }
        return codec;
    }
}
