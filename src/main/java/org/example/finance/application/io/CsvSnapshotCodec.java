package org.example.finance.application.io;

import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import org.example.finance.application.FinanceDataSnapshot;
import org.example.finance.domain.model.BankAccount;
import org.example.finance.domain.model.Category;
import org.example.finance.domain.model.Operation;
import org.example.finance.domain.model.OperationType;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class CsvSnapshotCodec implements SnapshotCodec {
    private final CsvMapper mapper = new CsvMapper();

    @Override
    public void write(FinanceDataSnapshot snapshot, Path path) throws IOException {
        List<CsvRow> rows = new ArrayList<>();

        for (BankAccount account : snapshot.getAccounts()) {
            rows.add(CsvRow.forAccount(account));
        }
        for (Category category : snapshot.getCategories()) {
            rows.add(CsvRow.forCategory(category));
        }
        for (Operation operation : snapshot.getOperations()) {
            rows.add(CsvRow.forOperation(operation));
        }

        CsvSchema schema = mapper.schemaFor(CsvRow.class).withHeader();
        mapper.writer(schema).writeValue(path.toFile(), rows);
    }

    @Override
    public FinanceDataSnapshot read(Path path) throws IOException {
        CsvSchema schema = mapper.schemaFor(CsvRow.class).withHeader();
        MappingIterator<CsvRow> iterator = mapper.readerFor(CsvRow.class).with(schema).readValues(path.toFile());

        List<BankAccount> accounts = new ArrayList<>();
        List<Category> categories = new ArrayList<>();
        List<Operation> operations = new ArrayList<>();

        while (iterator.hasNext()) {
            CsvRow row = iterator.next();
            if ("ACCOUNT".equals(row.recordType)) {
                BigDecimal openingBalance = row.openingBalance == null || row.openingBalance.isBlank()
                        ? new BigDecimal(row.balance)
                        : new BigDecimal(row.openingBalance);
                accounts.add(new BankAccount(
                        UUID.fromString(row.id),
                        row.name,
                        openingBalance,
                        new BigDecimal(row.balance)
                ));
            } else if ("CATEGORY".equals(row.recordType)) {
                categories.add(new Category(
                        UUID.fromString(row.id),
                        OperationType.valueOf(row.type),
                        row.name
                ));
            } else if ("OPERATION".equals(row.recordType)) {
                operations.add(new Operation(
                        UUID.fromString(row.id),
                        OperationType.valueOf(row.type),
                        UUID.fromString(row.bankAccountId),
                        new BigDecimal(row.amount),
                        LocalDate.parse(row.date),
                        row.description,
                        UUID.fromString(row.categoryId)
                ));
            }
        }

        return new FinanceDataSnapshot(accounts, categories, operations);
    }

    public static final class CsvRow {
        public String recordType;
        public String id;
        public String name;
        public String openingBalance;
        public String balance;
        public String type;
        public String bankAccountId;
        public String amount;
        public String date;
        public String description;
        public String categoryId;

        public CsvRow() {
        }

        public static CsvRow forAccount(BankAccount account) {
            CsvRow row = new CsvRow();
            row.recordType = "ACCOUNT";
            row.id = account.getId().toString();
            row.name = account.getName();
            row.openingBalance = account.getOpeningBalance().toPlainString();
            row.balance = account.getBalance().toPlainString();
            return row;
        }

        public static CsvRow forCategory(Category category) {
            CsvRow row = new CsvRow();
            row.recordType = "CATEGORY";
            row.id = category.getId().toString();
            row.name = category.getName();
            row.type = category.getType().name();
            return row;
        }

        public static CsvRow forOperation(Operation operation) {
            CsvRow row = new CsvRow();
            row.recordType = "OPERATION";
            row.id = operation.getId().toString();
            row.type = operation.getType().name();
            row.bankAccountId = operation.getBankAccountId().toString();
            row.amount = operation.getAmount().toPlainString();
            row.date = operation.getDate().toString();
            row.description = operation.getDescription();
            row.categoryId = operation.getCategoryId().toString();
            return row;
        }
    }
}
