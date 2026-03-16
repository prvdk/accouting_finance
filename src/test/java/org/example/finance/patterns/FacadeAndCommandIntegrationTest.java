package org.example.finance.patterns;

import org.example.finance.application.command.CommandExecutor;
import org.example.finance.application.command.impl.CreateBankAccountCommand;
import org.example.finance.application.command.impl.CreateCategoryCommand;
import org.example.finance.application.command.impl.CreateOperationCommand;
import org.example.finance.application.command.impl.GroupOperationsByCategoryCommand;
import org.example.finance.application.command.impl.MeasuringCommandExecutor;
import org.example.finance.application.facade.AnalyticsFacade;
import org.example.finance.application.facade.BankAccountFacade;
import org.example.finance.application.facade.CategoryFacade;
import org.example.finance.application.facade.OperationFacade;
import org.example.finance.application.facade.impl.DefaultAnalyticsFacade;
import org.example.finance.application.facade.impl.DefaultBankAccountFacade;
import org.example.finance.application.facade.impl.DefaultCategoryFacade;
import org.example.finance.application.facade.impl.DefaultOperationFacade;
import org.example.finance.application.impl.DefaultAnalyticsService;
import org.example.finance.application.impl.DefaultBalanceService;
import org.example.finance.application.impl.DefaultBankAccountService;
import org.example.finance.application.impl.DefaultCategoryService;
import org.example.finance.application.impl.DefaultOperationService;
import org.example.finance.application.impl.DefaultStatisticsService;
import org.example.finance.domain.factory.impl.DefaultBankAccountFactory;
import org.example.finance.domain.factory.impl.DefaultCategoryFactory;
import org.example.finance.domain.factory.impl.DefaultOperationFactory;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FacadeAndCommandIntegrationTest {
    private CommandExecutor commandExecutor;
    private BankAccountFacade bankAccountFacade;
    private CategoryFacade categoryFacade;
    private OperationFacade operationFacade;
    private AnalyticsFacade analyticsFacade;

    @BeforeEach
    void setUp() {
        BankAccountRepository bankAccountRepository = new InMemoryBankAccountRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        OperationRepository operationRepository = new InMemoryOperationRepository();

        DefaultBalanceService balanceService = new DefaultBalanceService(bankAccountRepository, operationRepository);
        bankAccountFacade = new DefaultBankAccountFacade(new DefaultBankAccountService(
                bankAccountRepository,
                operationRepository,
                new DefaultBankAccountFactory()
        ));
        categoryFacade = new DefaultCategoryFacade(new DefaultCategoryService(
                categoryRepository,
                operationRepository,
                new DefaultCategoryFactory()
        ));
        operationFacade = new DefaultOperationFacade(new DefaultOperationService(
                operationRepository,
                bankAccountRepository,
                categoryRepository,
                balanceService,
                new DefaultOperationFactory(),
                true
        ));
        analyticsFacade = new DefaultAnalyticsFacade(new DefaultAnalyticsService(
                operationRepository,
                categoryRepository
        ));
        commandExecutor = new MeasuringCommandExecutor(new DefaultStatisticsService());
    }

    @Test
    void shouldExecuteUserScenariosThroughFacadeAndCommand() {
        BankAccount account = commandExecutor.execute(new CreateBankAccountCommand(
                bankAccountFacade,
                "Основной счет",
                BigDecimal.ZERO
        ));
        Category category = commandExecutor.execute(new CreateCategoryCommand(
                categoryFacade,
                OperationType.EXPENSE,
                "Кафе"
        ));
        Operation operation = commandExecutor.execute(new CreateOperationCommand(
                operationFacade,
                OperationType.EXPENSE,
                account.getId(),
                new BigDecimal("450"),
                LocalDate.of(2026, 3, 16),
                "Обед",
                category.getId()
        ));

        Map<String, BigDecimal> grouped = commandExecutor.execute(new GroupOperationsByCategoryCommand(
                analyticsFacade,
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 3, 31),
                OperationType.EXPENSE
        ));

        assertEquals(operation.getId(), operationFacade.getAll().get(0).getId());
        assertEquals(0, grouped.get("Кафе").compareTo(new BigDecimal("450")));
    }
}
