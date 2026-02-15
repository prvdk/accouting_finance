package org.example.finance.application;

import java.io.IOException;
import java.nio.file.Path;

public interface DataExchangeService {
    void exportData(DataFormat format, Path path) throws IOException;

    void importData(DataFormat format, Path path) throws IOException;
}
