package org.example.finance.application.io;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.finance.application.FinanceDataSnapshot;

import java.io.IOException;
import java.nio.file.Path;

public final class JsonSnapshotCodec implements SnapshotCodec {
    private final ObjectMapper mapper;

    public JsonSnapshotCodec() {
        this.mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public void write(FinanceDataSnapshot snapshot, Path path) throws IOException {
        mapper.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), snapshot);
    }

    @Override
    public FinanceDataSnapshot read(Path path) throws IOException {
        return mapper.readValue(path.toFile(), FinanceDataSnapshot.class);
    }
}
