package org.example.finance.application;

import java.util.List;
import java.util.function.Supplier;

public interface StatisticsService {
    void measure(String scenarioName, Runnable action);

    <T> T measure(String scenarioName, Supplier<T> action);

    List<ScenarioMetrics> getMetrics();
}
