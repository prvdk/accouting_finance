package org.example.finance;

import org.example.finance.application.BalanceService;
import org.example.finance.application.OperationService;
import org.example.finance.application.impl.DefaultBalanceService;
import org.example.finance.application.impl.DefaultOperationService;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefaultOperationServiceTest {
    private BankAccountRepository bankAccountRepository;
    private CategoryRepository categoryRepository;
    private OperationRepository operationRepository;
    private OperationService operationService;
    private BalanceService balanceService;

    private UUID accountId;
    private UUID incomeCategoryId;
    private UUID expenseCategoryId;

    @BeforeEach
    void setUp() {
        bankAccountRepository = new InMemoryBankAccountRepository();
        categoryRepository = new InMemoryCategoryRepository();
        operationRepository = new InMemoryOperationRepository();

        balanceService = new DefaultBalanceService(bankAccountRepository, operationRepository);
        operationService = new DefaultOperationService(
                operationRepository,
                bankAccountRepository,
                categoryRepository,
                balanceService,
                new DefaultOperationFactory(),
                true
        );

        BankAccount account = new BankAccount(UUID.randomUUID(), "Main", BigDecimal.ZERO);
        bankAccountRepository.save(account);
        accountId = account.getId();

        Category income = new Category(UUID.randomUUID(), OperationType.INCOME, "Salary");
        Category expense = new Category(UUID.randomUUID(), OperationType.EXPENSE, "Cafe");
        categoryRepository.save(income);
        categoryRepository.save(expense);
        incomeCategoryId = income.getId();
        expenseCategoryId = expense.getId();
    }

    @Test
    void shouldAdjustBalanceOnCreateUpdateDelete() {
        Operation salary = operationService.create(
                OperationType.INCOME,
                accountId,
                new BigDecimal("1000"),
                LocalDate.now(),
                "salary",
                incomeCategoryId
        );
        Operation coffee = operationService.create(
                OperationType.EXPENSE,
                accountId,
                new BigDecimal("300"),
                LocalDate.now(),
                "coffee",
                expenseCategoryId
        );

        assertAmount("700", bankAccountRepository.findById(accountId).orElseThrow().getBalance());

        operationService.update(
                coffee.getId(),
                OperationType.EXPENSE,
                accountId,
                new BigDecimal("500"),
                LocalDate.now(),
                "coffee+snack",
                expenseCategoryId
        );

        assertAmount("500", bankAccountRepository.findById(accountId).orElseThrow().getBalance());

        operationService.delete(salary.getId());

        assertAmount("-500", bankAccountRepository.findById(accountId).orElseThrow().getBalance());
    }

    @Test
    void shouldKeepOpeningBalanceDuringRecalculation() {
        BankAccount accountWithOpening = new BankAccount(UUID.randomUUID(), "Seeded", new BigDecimal("2000"));
        bankAccountRepository.save(accountWithOpening);

        operationService.create(
                OperationType.INCOME,
                accountWithOpening.getId(),
                new BigDecimal("500"),
                LocalDate.now(),
                "bonus",
                incomeCategoryId
        );
        operationService.create(
                OperationType.EXPENSE,
                accountWithOpening.getId(),
                new BigDecimal("100"),
                LocalDate.now(),
                "coffee",
                expenseCategoryId
        );

        bankAccountRepository.save(accountWithOpening.withBalance(BigDecimal.ZERO));
        balanceService.recalculateAccount(accountWithOpening.getId());

        assertAmount("2400", bankAccountRepository.findById(accountWithOpening.getId()).orElseThrow().getBalance());
    }

    @Test
    void shouldNotChangeBalanceWhenOperationUpdateValidationFails() {
        Operation salary = operationService.create(
                OperationType.INCOME,
                accountId,
                new BigDecimal("1000"),
                LocalDate.now(),
                "salary",
                incomeCategoryId
        );

        assertThrows(IllegalArgumentException.class, () -> operationService.update(
                salary.getId(),
                OperationType.INCOME,
                accountId,
                BigDecimal.ZERO,
                LocalDate.now(),
                "invalid salary",
                incomeCategoryId
        ));

        assertAmount("1000", bankAccountRepository.findById(accountId).orElseThrow().getBalance());
    }

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, actual.compareTo(new BigDecimal(expected)));
    }
}
