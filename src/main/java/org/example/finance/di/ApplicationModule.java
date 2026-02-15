package org.example.finance.di;

import org.example.finance.application.AnalyticsService;
import org.example.finance.application.BalanceService;
import org.example.finance.application.BankAccountService;
import org.example.finance.application.CategoryService;
import org.example.finance.application.DataExchangeService;
import org.example.finance.application.DataFormat;
import org.example.finance.application.OperationService;
import org.example.finance.application.StatisticsService;
import org.example.finance.application.impl.DefaultAnalyticsService;
import org.example.finance.application.impl.DefaultBalanceService;
import org.example.finance.application.impl.DefaultBankAccountService;
import org.example.finance.application.impl.DefaultCategoryService;
import org.example.finance.application.impl.DefaultDataExchangeService;
import org.example.finance.application.impl.DefaultOperationService;
import org.example.finance.application.impl.DefaultStatisticsService;
import org.example.finance.application.io.CsvSnapshotCodec;
import org.example.finance.application.io.JsonSnapshotCodec;
import org.example.finance.application.io.SnapshotCodec;
import org.example.finance.application.io.YamlSnapshotCodec;
import org.example.finance.domain.repository.BankAccountRepository;
import org.example.finance.domain.repository.CategoryRepository;
import org.example.finance.domain.repository.OperationRepository;
import org.example.finance.infrastructure.repository.InMemoryBankAccountRepository;
import org.example.finance.infrastructure.repository.InMemoryCategoryRepository;
import org.example.finance.infrastructure.repository.InMemoryOperationRepository;

import java.util.Map;

public final class ApplicationModule {
    private ApplicationModule() {
    }

    public static SimpleContainer bootstrap() {
        SimpleContainer container = new SimpleContainer();

        container.registerSingleton(BankAccountRepository.class, c -> new InMemoryBankAccountRepository());
        container.registerSingleton(CategoryRepository.class, c -> new InMemoryCategoryRepository());
        container.registerSingleton(OperationRepository.class, c -> new InMemoryOperationRepository());

        container.registerSingleton(BalanceService.class, c -> new DefaultBalanceService(
                c.resolve(BankAccountRepository.class),
                c.resolve(OperationRepository.class)
        ));

        container.registerSingleton(BankAccountService.class, c -> new DefaultBankAccountService(
                c.resolve(BankAccountRepository.class),
                c.resolve(OperationRepository.class)
        ));

        container.registerSingleton(CategoryService.class, c -> new DefaultCategoryService(
                c.resolve(CategoryRepository.class),
                c.resolve(OperationRepository.class)
        ));

        container.registerSingleton(OperationService.class, c -> new DefaultOperationService(
                c.resolve(OperationRepository.class),
                c.resolve(BankAccountRepository.class),
                c.resolve(CategoryRepository.class),
                c.resolve(BalanceService.class),
                true
        ));

        container.registerSingleton(AnalyticsService.class, c -> new DefaultAnalyticsService(
                c.resolve(OperationRepository.class),
                c.resolve(CategoryRepository.class)
        ));

        container.registerSingleton(DataExchangeService.class, c -> new DefaultDataExchangeService(
                c.resolve(BankAccountRepository.class),
                c.resolve(CategoryRepository.class),
                c.resolve(OperationRepository.class),
                c.resolve(BalanceService.class),
                Map.of(
                        DataFormat.JSON, new JsonSnapshotCodec(),
                        DataFormat.YAML, new YamlSnapshotCodec(),
                        DataFormat.CSV, new CsvSnapshotCodec()
                )
        ));

        container.registerSingleton(StatisticsService.class, c -> new DefaultStatisticsService());

        return container;
    }
}
