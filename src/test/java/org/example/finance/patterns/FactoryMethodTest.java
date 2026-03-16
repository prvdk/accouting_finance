package org.example.finance.patterns;

import org.example.finance.domain.factory.BankAccountFactory;
import org.example.finance.domain.factory.CategoryFactory;
import org.example.finance.domain.factory.OperationFactory;
import org.example.finance.domain.factory.impl.DefaultBankAccountFactory;
import org.example.finance.domain.factory.impl.DefaultCategoryFactory;
import org.example.finance.domain.factory.impl.DefaultOperationFactory;
import org.example.finance.domain.model.BankAccount;
import org.example.finance.domain.model.Category;
import org.example.finance.domain.model.Operation;
import org.example.finance.domain.model.OperationType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class FactoryMethodTest {
    @Test
    void shouldCreateDomainEntitiesThroughFactories() {
        BankAccountFactory bankAccountFactory = new DefaultBankAccountFactory();
        CategoryFactory categoryFactory = new DefaultCategoryFactory();
        OperationFactory operationFactory = new DefaultOperationFactory();

        BankAccount account = bankAccountFactory.create("Основной счет", new BigDecimal("1500"));
        Category category = categoryFactory.create(OperationType.EXPENSE, "Кафе");
        Operation operation = operationFactory.create(
                OperationType.EXPENSE,
                account.getId(),
                new BigDecimal("350"),
                LocalDate.of(2026, 3, 16),
                "Обед",
                category.getId()
        );

        assertNotNull(account.getId());
        assertEquals(0, account.getOpeningBalance().compareTo(new BigDecimal("1500")));
        assertNotNull(category.getId());
        assertEquals(OperationType.EXPENSE, category.getType());
        assertNotNull(operation.getId());
        assertEquals(account.getId(), operation.getBankAccountId());
        assertEquals(category.getId(), operation.getCategoryId());
    }

    @Test
    void shouldDefaultOpeningBalanceToZeroInBankAccountFactory() {
        BankAccount account = new DefaultBankAccountFactory().create("Резерв", null);

        assertEquals(0, account.getOpeningBalance().compareTo(BigDecimal.ZERO));
        assertEquals(0, account.getBalance().compareTo(BigDecimal.ZERO));
    }
}
