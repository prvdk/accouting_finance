package org.example.finance.application;

public record ScenarioMetrics(String scenarioName, long invocations, double averageMs, double maxMs) {
}
