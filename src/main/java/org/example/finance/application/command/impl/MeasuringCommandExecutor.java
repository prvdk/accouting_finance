package org.example.finance.application.command.impl;

import org.example.finance.application.StatisticsService;
import org.example.finance.application.command.Command;
import org.example.finance.application.command.CommandExecutor;

public final class MeasuringCommandExecutor implements CommandExecutor {
    private final StatisticsService statisticsService;

    public MeasuringCommandExecutor(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @Override
    public <T> T execute(Command<T> command) {
        return statisticsService.measure(command.name(), command::execute);
    }
}
