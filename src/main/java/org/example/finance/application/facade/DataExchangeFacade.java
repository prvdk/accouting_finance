package org.example.finance.application.facade;

import org.example.finance.application.DataFormat;

import java.io.IOException;
import java.nio.file.Path;

public interface DataExchangeFacade {
    void exportData(DataFormat format, Path path) throws IOException;

    void importData(DataFormat format, Path path) throws IOException;
}
