package org.example.finance.application.impl;

import org.example.finance.application.ScenarioMetrics;
import org.example.finance.application.StatisticsService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class DefaultStatisticsService implements StatisticsService {
    private final Map<String, List<Long>> nanosByScenario = new LinkedHashMap<>();

    @Override
    public void measure(String scenarioName, Runnable action) {
        long started = System.nanoTime();
        try {
            action.run();
        } finally {
            long elapsed = System.nanoTime() - started;
            nanosByScenario.computeIfAbsent(scenarioName, ignored -> new ArrayList<>()).add(elapsed);
        }
    }

    @Override
    public <T> T measure(String scenarioName, Supplier<T> action) {
        long started = System.nanoTime();
        try {
            return action.get();
        } finally {
            long elapsed = System.nanoTime() - started;
            nanosByScenario.computeIfAbsent(scenarioName, ignored -> new ArrayList<>()).add(elapsed);
        }
    }

    @Override
    public List<ScenarioMetrics> getMetrics() {
        return nanosByScenario.entrySet().stream()
                .map(entry -> {
                    List<Long> values = entry.getValue();
                    long count = values.size();
                    double averageMs = values.stream().mapToDouble(value -> value / 1_000_000.0).average().orElse(0.0);
                    double maxMs = values.stream().mapToDouble(value -> value / 1_000_000.0).max().orElse(0.0);
                    return new ScenarioMetrics(entry.getKey(), count, averageMs, maxMs);
                })
                .sorted(Comparator.comparing(ScenarioMetrics::scenarioName))
                .toList();
    }
}
