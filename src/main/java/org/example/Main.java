package org.example;

import org.example.finance.application.AnalyticsService;
import org.example.finance.application.BalanceService;
import org.example.finance.application.BankAccountService;
import org.example.finance.application.CategoryService;
import org.example.finance.application.DataExchangeService;
import org.example.finance.application.DataFormat;
import org.example.finance.application.OperationService;
import org.example.finance.application.ScenarioMetrics;
import org.example.finance.application.StatisticsService;
import org.example.finance.di.ApplicationModule;
import org.example.finance.di.SimpleContainer;
import org.example.finance.domain.model.BankAccount;
import org.example.finance.domain.model.Category;
import org.example.finance.domain.model.Operation;
import org.example.finance.domain.model.OperationType;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) throws IOException {
        SimpleContainer container = ApplicationModule.bootstrap();

        BankAccountService bankAccountService = container.resolve(BankAccountService.class);
        CategoryService categoryService = container.resolve(CategoryService.class);
        OperationService operationService = container.resolve(OperationService.class);
        AnalyticsService analyticsService = container.resolve(AnalyticsService.class);
        DataExchangeService dataExchangeService = container.resolve(DataExchangeService.class);
        BalanceService balanceService = container.resolve(BalanceService.class);
        StatisticsService statisticsService = container.resolve(StatisticsService.class);

        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate monthEnd = today.withDayOfMonth(today.lengthOfMonth());

        BankAccount mainAccount = statisticsService.measure(
                "create-account",
                () -> bankAccountService.create("Основной счет", BigDecimal.ZERO)
        );
        BankAccount reserveAccount = statisticsService.measure(
                "create-account",
                () -> bankAccountService.create("Резервный счет", BigDecimal.ZERO)
        );
        bankAccountService.rename(reserveAccount.getId(), "Резерв");
        BankAccount tempAccount = bankAccountService.create("Временный счет", BigDecimal.ZERO);
        bankAccountService.delete(tempAccount.getId());

        Category salary = categoryService.create(OperationType.INCOME, "Зарплата");
        Category cashback = categoryService.create(OperationType.INCOME, "Кэшбэк");
        Category cafes = categoryService.create(OperationType.EXPENSE, "Кафе");
        Category health = categoryService.create(OperationType.EXPENSE, "Здоровье");
        Category tempCategory = categoryService.create(OperationType.EXPENSE, "Удалить");
        categoryService.update(cafes.getId(), OperationType.EXPENSE, "Кафе и рестораны");
        categoryService.delete(tempCategory.getId());

        Operation salaryOp = statisticsService.measure("create-operation", () -> operationService.create(
                OperationType.INCOME,
                mainAccount.getId(),
                new BigDecimal("120000"),
                today.minusDays(10),
                "Зарплата за месяц",
                salary.getId()
        ));
        Operation cafeOp = statisticsService.measure("create-operation", () -> operationService.create(
                OperationType.EXPENSE,
                mainAccount.getId(),
                new BigDecimal("2500"),
                today.minusDays(8),
                "Кофе и обед",
                cafes.getId()
        ));
        operationService.create(
                OperationType.EXPENSE,
                mainAccount.getId(),
                new BigDecimal("8000"),
                today.minusDays(6),
                "Аптека и анализы",
                health.getId()
        );
        operationService.create(
                OperationType.INCOME,
                reserveAccount.getId(),
                new BigDecimal("1200"),
                today.minusDays(5),
                "Кэшбэк по карте",
                cashback.getId()
        );

        operationService.update(
                cafeOp.getId(),
                OperationType.EXPENSE,
                mainAccount.getId(),
                new BigDecimal("3000"),
                today.minusDays(8),
                "Обед с коллегами",
                cafes.getId()
        );

        operationService.delete(salaryOp.getId());
        operationService.create(
                OperationType.INCOME,
                mainAccount.getId(),
                new BigDecimal("125000"),
                today.minusDays(10),
                "Исправленная зарплата",
                salary.getId()
        );

        printAccounts("Состояние счетов после CRUD", bankAccountService.getAll());
        printOperations("Операции", operationService.getAll());

        BigDecimal netFlow = analyticsService.calculateNetFlow(monthStart, monthEnd);
        Map<String, BigDecimal> expenseByCategory = analyticsService.groupByCategory(monthStart, monthEnd, OperationType.EXPENSE);
        System.out.println();
        System.out.println("Аналитика за период " + monthStart + " .. " + monthEnd);
        System.out.println("Разница доходов и расходов: " + netFlow);
        System.out.println("Расходы по категориям:");
        expenseByCategory.forEach((category, amount) -> System.out.println(" - " + category + ": " + amount));

        Path exportDir = Path.of("build", "demo-output");
        Path jsonPath = exportDir.resolve("finance-data.json");
        Path yamlPath = exportDir.resolve("finance-data.yaml");
        Path csvPath = exportDir.resolve("finance-data.csv");
        dataExchangeService.exportData(DataFormat.JSON, jsonPath);
        dataExchangeService.exportData(DataFormat.YAML, yamlPath);
        dataExchangeService.exportData(DataFormat.CSV, csvPath);
        System.out.println();
        System.out.println("Данные экспортированы:");
        System.out.println(" - " + jsonPath.toAbsolutePath());
        System.out.println(" - " + yamlPath.toAbsolutePath());
        System.out.println(" - " + csvPath.toAbsolutePath());

        List<Operation> currentOperations = operationService.getAll();
        if (!currentOperations.isEmpty()) {
            operationService.delete(currentOperations.get(0).getId());
        }
        balanceService.recalculateAll();
        printAccounts("Счета после удаления операции и ручного пересчета", bankAccountService.getAll());

        dataExchangeService.importData(DataFormat.JSON, jsonPath);
        balanceService.recalculateAll();
        printAccounts("Счета после импорта из JSON и ручного пересчета", bankAccountService.getAll());

        System.out.println();
        System.out.println("Статистика сценариев (мс):");
        for (ScenarioMetrics metrics : statisticsService.getMetrics()) {
            System.out.printf(
                    " - %s: вызовов=%d, avg=%.3f, max=%.3f%n",
                    metrics.scenarioName(),
                    metrics.invocations(),
                    metrics.averageMs(),
                    metrics.maxMs()
            );
        }
    }

    private static void printAccounts(String title, List<BankAccount> accounts) {
        System.out.println();
        System.out.println(title + ":");
        for (BankAccount account : accounts) {
            System.out.println(" - " + account.getName() + " [" + account.getId() + "] balance=" + account.getBalance());
        }
    }

    private static void printOperations(String title, List<Operation> operations) {
        System.out.println();
        System.out.println(title + ":");
        for (Operation operation : operations) {
            System.out.println(" - " + operation.getDate()
                    + " " + operation.getType()
                    + " amount=" + operation.getAmount()
                    + " accountId=" + operation.getBankAccountId()
                    + " categoryId=" + operation.getCategoryId()
                    + (operation.getDescription() == null ? "" : " (" + operation.getDescription() + ")"));
        }
    }
}
