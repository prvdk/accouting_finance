package org.example.finance.application.importer;

import java.io.IOException;
import java.nio.file.Path;

public interface SnapshotImporter {
    void importFrom(Path path) throws IOException;
}
