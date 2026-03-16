package org.example;

import org.example.finance.application.ScenarioMetrics;
import org.example.finance.application.StatisticsService;
import org.example.finance.application.DataFormat;
import org.example.finance.application.command.CommandExecutor;
import org.example.finance.application.command.impl.CalculateNetFlowCommand;
import org.example.finance.application.command.impl.CalculateTotalAmountByTypeCommand;
import org.example.finance.application.command.impl.CreateBankAccountCommand;
import org.example.finance.application.command.impl.CreateCategoryCommand;
import org.example.finance.application.command.impl.CreateOperationCommand;
import org.example.finance.application.command.impl.DeleteBankAccountCommand;
import org.example.finance.application.command.impl.DeleteCategoryCommand;
import org.example.finance.application.command.impl.DeleteOperationCommand;
import org.example.finance.application.command.impl.ExportDataCommand;
import org.example.finance.application.command.impl.GroupOperationsByCategoryCommand;
import org.example.finance.application.command.impl.ImportDataCommand;
import org.example.finance.application.command.impl.RecalculateAllBalancesCommand;
import org.example.finance.application.command.impl.RenameBankAccountCommand;
import org.example.finance.application.command.impl.UpdateCategoryCommand;
import org.example.finance.application.command.impl.UpdateOperationCommand;
import org.example.finance.application.facade.BankAccountFacade;
import org.example.finance.application.facade.BalanceFacade;
import org.example.finance.application.facade.CategoryFacade;
import org.example.finance.application.facade.DataExchangeFacade;
import org.example.finance.application.facade.OperationFacade;
import org.example.finance.application.facade.AnalyticsFacade;
import org.example.finance.di.ApplicationModule;
import org.example.finance.di.SimpleContainer;
import org.example.finance.domain.model.BankAccount;
import org.example.finance.domain.model.Category;
import org.example.finance.domain.model.Operation;
import org.example.finance.domain.model.OperationType;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        SimpleContainer container = ApplicationModule.bootstrap();

        CommandExecutor commandExecutor = container.resolve(CommandExecutor.class);
        BankAccountFacade bankAccountFacade = container.resolve(BankAccountFacade.class);
        CategoryFacade categoryFacade = container.resolve(CategoryFacade.class);
        OperationFacade operationFacade = container.resolve(OperationFacade.class);
        AnalyticsFacade analyticsFacade = container.resolve(AnalyticsFacade.class);
        DataExchangeFacade dataExchangeFacade = container.resolve(DataExchangeFacade.class);
        BalanceFacade balanceFacade = container.resolve(BalanceFacade.class);
        StatisticsService statisticsService = container.resolve(StatisticsService.class);

        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate monthEnd = today.withDayOfMonth(today.lengthOfMonth());

        BankAccount mainAccount = commandExecutor.execute(new CreateBankAccountCommand(
                bankAccountFacade,
                "Основной счет",
                BigDecimal.ZERO
        ));
        BankAccount reserveAccount = commandExecutor.execute(new CreateBankAccountCommand(
                bankAccountFacade,
                "Резервный счет",
                BigDecimal.ZERO
        ));
        commandExecutor.execute(new RenameBankAccountCommand(bankAccountFacade, reserveAccount.getId(), "Резерв"));
        BankAccount tempAccount = commandExecutor.execute(new CreateBankAccountCommand(
                bankAccountFacade,
                "Временный счет",
                BigDecimal.ZERO
        ));
        commandExecutor.execute(new DeleteBankAccountCommand(bankAccountFacade, tempAccount.getId()));

        Category salary = commandExecutor.execute(new CreateCategoryCommand(
                categoryFacade,
                OperationType.INCOME,
                "Зарплата"
        ));
        Category cashback = commandExecutor.execute(new CreateCategoryCommand(
                categoryFacade,
                OperationType.INCOME,
                "Кэшбэк"
        ));
        Category cafes = commandExecutor.execute(new CreateCategoryCommand(
                categoryFacade,
                OperationType.EXPENSE,
                "Кафе"
        ));
        Category health = commandExecutor.execute(new CreateCategoryCommand(
                categoryFacade,
                OperationType.EXPENSE,
                "Здоровье"
        ));
        Category tempCategory = commandExecutor.execute(new CreateCategoryCommand(
                categoryFacade,
                OperationType.EXPENSE,
                "Удалить"
        ));
        commandExecutor.execute(new UpdateCategoryCommand(
                categoryFacade,
                cafes.getId(),
                OperationType.EXPENSE,
                "Кафе и рестораны"
        ));
        commandExecutor.execute(new DeleteCategoryCommand(categoryFacade, tempCategory.getId()));

        Operation salaryOp = commandExecutor.execute(new CreateOperationCommand(
                operationFacade,
                OperationType.INCOME,
                mainAccount.getId(),
                new BigDecimal("120000"),
                today.minusDays(10),
                "Зарплата за месяц",
                salary.getId()
        ));
        Operation cafeOp = commandExecutor.execute(new CreateOperationCommand(
                operationFacade,
                OperationType.EXPENSE,
                mainAccount.getId(),
                new BigDecimal("2500"),
                today.minusDays(8),
                "Кофе и обед",
                cafes.getId()
        ));
        commandExecutor.execute(new CreateOperationCommand(
                operationFacade,
                OperationType.EXPENSE,
                mainAccount.getId(),
                new BigDecimal("8000"),
                today.minusDays(6),
                "Аптека и анализы",
                health.getId()
        ));
        commandExecutor.execute(new CreateOperationCommand(
                operationFacade,
                OperationType.INCOME,
                reserveAccount.getId(),
                new BigDecimal("1200"),
                today.minusDays(5),
                "Кэшбэк по карте",
                cashback.getId()
        ));

        commandExecutor.execute(new UpdateOperationCommand(
                operationFacade,
                cafeOp.getId(),
                OperationType.EXPENSE,
                mainAccount.getId(),
                new BigDecimal("3000"),
                today.minusDays(8),
                "Обед с коллегами",
                cafes.getId()
        ));

        commandExecutor.execute(new DeleteOperationCommand(operationFacade, salaryOp.getId()));
        commandExecutor.execute(new CreateOperationCommand(
                operationFacade,
                OperationType.INCOME,
                mainAccount.getId(),
                new BigDecimal("125000"),
                today.minusDays(10),
                "Исправленная зарплата",
                salary.getId()
        ));

        printAccounts("Состояние счетов после CRUD", bankAccountFacade.getAll());
        printOperations("Операции", operationFacade.getAll());

        BigDecimal netFlow = commandExecutor.execute(new CalculateNetFlowCommand(
                analyticsFacade,
                monthStart,
                monthEnd
        ));
        BigDecimal totalIncome = commandExecutor.execute(new CalculateTotalAmountByTypeCommand(
                analyticsFacade,
                monthStart,
                monthEnd,
                OperationType.INCOME
        ));
        Map<String, BigDecimal> expenseByCategory = commandExecutor.execute(new GroupOperationsByCategoryCommand(
                analyticsFacade,
                monthStart,
                monthEnd,
                OperationType.EXPENSE
        ));
        System.out.println();
        System.out.println("Аналитика за период " + monthStart + " .. " + monthEnd);
        System.out.println("Разница доходов и расходов: " + netFlow);
        System.out.println("Общая сумма доходов: " + totalIncome);
        System.out.println("Расходы по категориям:");
        expenseByCategory.forEach((category, amount) -> System.out.println(" - " + category + ": " + amount));

        Path exportDir = Path.of("build", "demo-output");
        Path jsonPath = exportDir.resolve("finance-data.json");
        Path yamlPath = exportDir.resolve("finance-data.yaml");
        Path csvPath = exportDir.resolve("finance-data.csv");
        commandExecutor.execute(new ExportDataCommand(dataExchangeFacade, DataFormat.JSON, jsonPath));
        commandExecutor.execute(new ExportDataCommand(dataExchangeFacade, DataFormat.YAML, yamlPath));
        commandExecutor.execute(new ExportDataCommand(dataExchangeFacade, DataFormat.CSV, csvPath));
        System.out.println();
        System.out.println("Данные экспортированы:");
        System.out.println(" - " + jsonPath.toAbsolutePath());
        System.out.println(" - " + yamlPath.toAbsolutePath());
        System.out.println(" - " + csvPath.toAbsolutePath());

        List<Operation> currentOperations = operationFacade.getAll();
        if (!currentOperations.isEmpty()) {
            commandExecutor.execute(new DeleteOperationCommand(operationFacade, currentOperations.get(0).getId()));
        }
        commandExecutor.execute(new RecalculateAllBalancesCommand(balanceFacade));
        printAccounts("Счета после удаления операции и ручного пересчета", bankAccountFacade.getAll());

        commandExecutor.execute(new ImportDataCommand(dataExchangeFacade, DataFormat.JSON, jsonPath));
        commandExecutor.execute(new RecalculateAllBalancesCommand(balanceFacade));
        printAccounts("Счета после импорта из JSON и ручного пересчета", bankAccountFacade.getAll());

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
