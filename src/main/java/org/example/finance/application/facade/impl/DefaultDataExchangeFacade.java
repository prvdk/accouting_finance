package org.example.finance.application.facade.impl;

import org.example.finance.application.DataExchangeService;
import org.example.finance.application.DataFormat;
import org.example.finance.application.facade.DataExchangeFacade;

import java.io.IOException;
import java.nio.file.Path;

public final class DefaultDataExchangeFacade implements DataExchangeFacade {
    private final DataExchangeService dataExchangeService;

    public DefaultDataExchangeFacade(DataExchangeService dataExchangeService) {
        this.dataExchangeService = dataExchangeService;
    }

    @Override
    public void exportData(DataFormat format, Path path) throws IOException {
        dataExchangeService.exportData(format, path);
    }

    @Override
    public void importData(DataFormat format, Path path) throws IOException {
        dataExchangeService.importData(format, path);
    }
}
