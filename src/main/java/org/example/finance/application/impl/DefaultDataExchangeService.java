package org.example.finance.application.impl;

import org.example.finance.application.BalanceService;
import org.example.finance.application.DataExchangeService;
import org.example.finance.application.DataFormat;
import org.example.finance.application.FinanceDataSnapshot;
import org.example.finance.application.importer.SnapshotImporter;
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
    private final Map<DataFormat, SnapshotCodec> exportCodecs;
    private final Map<DataFormat, SnapshotImporter> importers;

    public DefaultDataExchangeService(
            BankAccountRepository bankAccountRepository,
            CategoryRepository categoryRepository,
            OperationRepository operationRepository,
            BalanceService balanceService,
            Map<DataFormat, SnapshotCodec> exportCodecs,
            Map<DataFormat, SnapshotImporter> importers
    ) {
        this.bankAccountRepository = bankAccountRepository;
        this.categoryRepository = categoryRepository;
        this.operationRepository = operationRepository;
        this.balanceService = balanceService;
        this.exportCodecs = exportCodecs;
        this.importers = importers;
    }

    @Override
    public void exportData(DataFormat format, Path path) throws IOException {
        SnapshotCodec codec = requireExportCodec(format);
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
        SnapshotImporter importer = requireImporter(format);
        importer.importFrom(path);
    }

    private SnapshotCodec requireExportCodec(DataFormat format) {
        SnapshotCodec codec = exportCodecs.get(format);
        if (codec == null) {
            throw new IllegalArgumentException("No codec configured for format: " + format);
        }
        return codec;
    }

    private SnapshotImporter requireImporter(DataFormat format) {
        SnapshotImporter importer = importers.get(format);
        if (importer == null) {
            throw new IllegalArgumentException("No importer configured for format: " + format);
        }
        return importer;
    }
}
