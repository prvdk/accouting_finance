package org.example.finance.di;

import org.example.finance.application.AnalyticsService;
import org.example.finance.application.BalanceService;
import org.example.finance.application.BankAccountService;
import org.example.finance.application.CategoryService;
import org.example.finance.application.DataExchangeService;
import org.example.finance.application.DataExchangeService;
import org.example.finance.application.DataFormat;
import org.example.finance.application.OperationService;
import org.example.finance.application.StatisticsService;
import org.example.finance.application.command.CommandExecutor;
import org.example.finance.application.command.impl.MeasuringCommandExecutor;
import org.example.finance.application.facade.AnalyticsFacade;
import org.example.finance.application.facade.BankAccountFacade;
import org.example.finance.application.facade.BalanceFacade;
import org.example.finance.application.facade.CategoryFacade;
import org.example.finance.application.facade.DataExchangeFacade;
import org.example.finance.application.facade.OperationFacade;
import org.example.finance.application.facade.impl.DefaultAnalyticsFacade;
import org.example.finance.application.facade.impl.DefaultBankAccountFacade;
import org.example.finance.application.facade.impl.DefaultBalanceFacade;
import org.example.finance.application.facade.impl.DefaultCategoryFacade;
import org.example.finance.application.facade.impl.DefaultDataExchangeFacade;
import org.example.finance.application.facade.impl.DefaultOperationFacade;
import org.example.finance.application.impl.DefaultAnalyticsService;
import org.example.finance.application.impl.DefaultBalanceService;
import org.example.finance.application.impl.DefaultBankAccountService;
import org.example.finance.application.impl.DefaultCategoryService;
import org.example.finance.application.impl.DefaultDataExchangeService;
import org.example.finance.application.impl.DefaultOperationService;
import org.example.finance.application.impl.DefaultStatisticsService;
import org.example.finance.application.importer.CsvSnapshotImporter;
import org.example.finance.application.importer.JsonSnapshotImporter;
import org.example.finance.application.importer.SnapshotImporter;
import org.example.finance.application.importer.YamlSnapshotImporter;
import org.example.finance.application.io.CsvSnapshotCodec;
import org.example.finance.application.io.JsonSnapshotCodec;
import org.example.finance.application.io.SnapshotCodec;
import org.example.finance.application.io.YamlSnapshotCodec;
import org.example.finance.domain.factory.BankAccountFactory;
import org.example.finance.domain.factory.CategoryFactory;
import org.example.finance.domain.factory.OperationFactory;
import org.example.finance.domain.factory.impl.DefaultBankAccountFactory;
import org.example.finance.domain.factory.impl.DefaultCategoryFactory;
import org.example.finance.domain.factory.impl.DefaultOperationFactory;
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

        container.registerSingleton(BankAccountFactory.class, c -> new DefaultBankAccountFactory());
        container.registerSingleton(CategoryFactory.class, c -> new DefaultCategoryFactory());
        container.registerSingleton(OperationFactory.class, c -> new DefaultOperationFactory());

        container.registerSingleton(BalanceService.class, c -> new DefaultBalanceService(
                c.resolve(BankAccountRepository.class),
                c.resolve(OperationRepository.class)
        ));

        container.registerSingleton(BankAccountService.class, c -> new DefaultBankAccountService(
                c.resolve(BankAccountRepository.class),
                c.resolve(OperationRepository.class),
                c.resolve(BankAccountFactory.class)
        ));

        container.registerSingleton(CategoryService.class, c -> new DefaultCategoryService(
                c.resolve(CategoryRepository.class),
                c.resolve(OperationRepository.class),
                c.resolve(CategoryFactory.class)
        ));

        container.registerSingleton(OperationService.class, c -> new DefaultOperationService(
                c.resolve(OperationRepository.class),
                c.resolve(BankAccountRepository.class),
                c.resolve(CategoryRepository.class),
                c.resolve(BalanceService.class),
                c.resolve(OperationFactory.class),
                true
        ));

        container.registerSingleton(AnalyticsService.class, c -> new DefaultAnalyticsService(
                c.resolve(OperationRepository.class),
                c.resolve(CategoryRepository.class)
        ));

        container.registerSingleton(JsonSnapshotCodec.class, c -> new JsonSnapshotCodec());
        container.registerSingleton(YamlSnapshotCodec.class, c -> new YamlSnapshotCodec());
        container.registerSingleton(CsvSnapshotCodec.class, c -> new CsvSnapshotCodec());

        container.registerSingleton(DataExchangeService.class, c -> new DefaultDataExchangeService(
                c.resolve(BankAccountRepository.class),
                c.resolve(CategoryRepository.class),
                c.resolve(OperationRepository.class),
                c.resolve(BalanceService.class),
                Map.of(
                        DataFormat.JSON, c.resolve(JsonSnapshotCodec.class),
                        DataFormat.YAML, c.resolve(YamlSnapshotCodec.class),
                        DataFormat.CSV, c.resolve(CsvSnapshotCodec.class)
                ),
                Map.of(
                        DataFormat.JSON, new JsonSnapshotImporter(
                                c.resolve(BankAccountRepository.class),
                                c.resolve(CategoryRepository.class),
                                c.resolve(OperationRepository.class),
                                c.resolve(BalanceService.class),
                                c.resolve(JsonSnapshotCodec.class)
                        ),
                        DataFormat.YAML, new YamlSnapshotImporter(
                                c.resolve(BankAccountRepository.class),
                                c.resolve(CategoryRepository.class),
                                c.resolve(OperationRepository.class),
                                c.resolve(BalanceService.class),
                                c.resolve(YamlSnapshotCodec.class)
                        ),
                        DataFormat.CSV, new CsvSnapshotImporter(
                                c.resolve(BankAccountRepository.class),
                                c.resolve(CategoryRepository.class),
                                c.resolve(OperationRepository.class),
                                c.resolve(BalanceService.class),
                                c.resolve(CsvSnapshotCodec.class)
                        )
                )
        ));

        container.registerSingleton(StatisticsService.class, c -> new DefaultStatisticsService());
        container.registerSingleton(CommandExecutor.class, c -> new MeasuringCommandExecutor(
                c.resolve(StatisticsService.class)
        ));

        container.registerSingleton(BankAccountFacade.class, c -> new DefaultBankAccountFacade(
                c.resolve(BankAccountService.class)
        ));
        container.registerSingleton(CategoryFacade.class, c -> new DefaultCategoryFacade(
                c.resolve(CategoryService.class)
        ));
        container.registerSingleton(OperationFacade.class, c -> new DefaultOperationFacade(
                c.resolve(OperationService.class)
        ));
        container.registerSingleton(AnalyticsFacade.class, c -> new DefaultAnalyticsFacade(
                c.resolve(AnalyticsService.class)
        ));
        container.registerSingleton(DataExchangeFacade.class, c -> new DefaultDataExchangeFacade(
                c.resolve(DataExchangeService.class)
        ));
        container.registerSingleton(BalanceFacade.class, c -> new DefaultBalanceFacade(
                c.resolve(BalanceService.class)
        ));

        return container;
    }
}
