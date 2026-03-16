package org.example.finance;

import org.example.finance.application.DataExchangeService;
import org.example.finance.application.DataFormat;
import org.example.finance.application.importer.CsvSnapshotImporter;
import org.example.finance.application.importer.JsonSnapshotImporter;
import org.example.finance.application.importer.SnapshotImporter;
import org.example.finance.application.importer.YamlSnapshotImporter;
import org.example.finance.application.impl.DefaultBalanceService;
import org.example.finance.application.impl.DefaultDataExchangeService;
import org.example.finance.application.io.CsvSnapshotCodec;
import org.example.finance.application.io.JsonSnapshotCodec;
import org.example.finance.application.io.SnapshotCodec;
import org.example.finance.application.io.YamlSnapshotCodec;
import org.example.finance.domain.model.BankAccount;
import org.example.finance.domain.model.Category;
import org.example.finance.domain.model.Operation;
import org.example.finance.domain.model.OperationType;
import org.example.finance.domain.repository.BankAccountRepository;
import org.example.finance.domain.repository.CategoryRepository;
import org.example.finance.domain.repository.OperationRepository;
import org.example.finance.infrastructure.repository.InMemoryBankAccountRepository;
import org.example.finance.infrastructure.repository.InMemoryCategoryRepository;
import org.example.finance.infrastructure.repository.InMemoryOperationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DefaultDataExchangeServiceTest {
    private BankAccountRepository bankAccountRepository;
    private CategoryRepository categoryRepository;
    private OperationRepository operationRepository;
    private DataExchangeService dataExchangeService;
    private DefaultBalanceService balanceService;

    @BeforeEach
    void setUp() {
        bankAccountRepository = new InMemoryBankAccountRepository();
        categoryRepository = new InMemoryCategoryRepository();
        operationRepository = new InMemoryOperationRepository();
        balanceService = new DefaultBalanceService(bankAccountRepository, operationRepository);

        Map<DataFormat, SnapshotCodec> codecs = Map.of(
                DataFormat.JSON, new JsonSnapshotCodec(),
                DataFormat.YAML, new YamlSnapshotCodec(),
                DataFormat.CSV, new CsvSnapshotCodec()
        );
        Map<DataFormat, SnapshotImporter> importers = Map.of(
                DataFormat.JSON, new JsonSnapshotImporter(
                        bankAccountRepository,
                        categoryRepository,
                        operationRepository,
                        balanceService,
                        codecs.get(DataFormat.JSON)
                ),
                DataFormat.YAML, new YamlSnapshotImporter(
                        bankAccountRepository,
                        categoryRepository,
                        operationRepository,
                        balanceService,
                        codecs.get(DataFormat.YAML)
                ),
                DataFormat.CSV, new CsvSnapshotImporter(
                        bankAccountRepository,
                        categoryRepository,
                        operationRepository,
                        balanceService,
                        codecs.get(DataFormat.CSV)
                )
        );

        dataExchangeService = new DefaultDataExchangeService(
                bankAccountRepository,
                categoryRepository,
                operationRepository,
                balanceService,
                codecs,
                importers
        );

        BankAccount account = new BankAccount(UUID.randomUUID(), "Main", new BigDecimal("2000"));
        Category category = new Category(UUID.randomUUID(), OperationType.INCOME, "Salary");
        Operation operation = new Operation(
                UUID.randomUUID(),
                OperationType.INCOME,
                account.getId(),
                new BigDecimal("1000"),
                LocalDate.of(2026, 2, 10),
                "salary",
                category.getId()
        );

        bankAccountRepository.save(account);
        categoryRepository.save(category);
        operationRepository.save(operation);
    }

    @Test
    void shouldExportAndImportJson(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("snapshot.json");

        dataExchangeService.exportData(DataFormat.JSON, file);

        bankAccountRepository.clear();
        categoryRepository.clear();
        operationRepository.clear();

        dataExchangeService.importData(DataFormat.JSON, file);

        assertImportedState();
    }

    @Test
    void shouldExportAndImportYaml(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("snapshot.yaml");

        dataExchangeService.exportData(DataFormat.YAML, file);

        bankAccountRepository.clear();
        categoryRepository.clear();
        operationRepository.clear();

        dataExchangeService.importData(DataFormat.YAML, file);

        assertImportedState();
    }

    @Test
    void shouldExportAndImportCsv(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("snapshot.csv");

        dataExchangeService.exportData(DataFormat.CSV, file);

        bankAccountRepository.clear();
        categoryRepository.clear();
        operationRepository.clear();

        dataExchangeService.importData(DataFormat.CSV, file);

        assertImportedState();
    }

    private void assertImportedState() {
        assertEquals(1, bankAccountRepository.findAll().size());
        assertEquals(1, categoryRepository.findAll().size());
        assertEquals(1, operationRepository.findAll().size());
        assertEquals(0, bankAccountRepository.findAll().get(0).getBalance().compareTo(new BigDecimal("3000")));
    }
}
