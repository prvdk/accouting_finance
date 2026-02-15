package org.example.finance.application.io;

import org.example.finance.application.FinanceDataSnapshot;

import java.io.IOException;
import java.nio.file.Path;

public interface SnapshotCodec {
    void write(FinanceDataSnapshot snapshot, Path path) throws IOException;

    FinanceDataSnapshot read(Path path) throws IOException;
}
