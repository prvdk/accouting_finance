package org.example.finance.application.command.impl;

import org.example.finance.application.DataFormat;
import org.example.finance.application.command.Command;
import org.example.finance.application.facade.DataExchangeFacade;

import java.io.UncheckedIOException;
import java.nio.file.Path;

public record ExportDataCommand(
        DataExchangeFacade facade,
        DataFormat format,
        Path path
) implements Command<Void> {
    @Override
    public String name() {
        return "export-data";
    }

    @Override
    public Void execute() {
        try {
            facade.exportData(format, path);
            return null;
        } catch (java.io.IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
