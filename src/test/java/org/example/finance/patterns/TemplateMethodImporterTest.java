package org.example.finance.patterns;

import org.example.finance.application.BalanceService;
import org.example.finance.application.FinanceDataSnapshot;
import org.example.finance.application.importer.AbstractSnapshotImporter;
import org.example.finance.application.impl.DefaultBalanceService;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TemplateMethodImporterTest {
    @Test
    void shouldUseSharedImportAlgorithmAndRecalculateBalances(@TempDir Path tempDir) throws IOException {
        BankAccountRepository bankAccountRepository = new InMemoryBankAccountRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        OperationRepository operationRepository = new InMemoryOperationRepository();
        BalanceService balanceService = new DefaultBalanceService(bankAccountRepository, operationRepository);

        bankAccountRepository.save(new BankAccount(UUID.randomUUID(), "Old", new BigDecimal("999")));

        BankAccount importedAccount = new BankAccount(UUID.randomUUID(), "Imported", new BigDecimal("1000"));
        Category importedCategory = new Category(UUID.randomUUID(), OperationType.INCOME, "Salary");
        Operation importedOperation = new Operation(
                UUID.randomUUID(),
                OperationType.INCOME,
                importedAccount.getId(),
                new BigDecimal("500"),
                LocalDate.of(2026, 3, 10),
                "salary",
                importedCategory.getId()
        );

        AbstractSnapshotImporter importer = new AbstractSnapshotImporter(
                bankAccountRepository,
                categoryRepository,
                operationRepository,
                balanceService
        ) {
            @Override
            protected FinanceDataSnapshot readSnapshot(Path path) {
                return new FinanceDataSnapshot(
                        List.of(importedAccount),
                        List.of(importedCategory),
                        List.of(importedOperation)
                );
            }
        };

        importer.importFrom(tempDir.resolve("ignored.txt"));

        assertEquals(1, bankAccountRepository.findAll().size());
        assertEquals("Imported", bankAccountRepository.findAll().get(0).getName());
        assertEquals(0, bankAccountRepository.findAll().get(0).getBalance().compareTo(new BigDecimal("1500")));
        assertEquals(1, categoryRepository.findAll().size());
        assertEquals(1, operationRepository.findAll().size());
    }
}
