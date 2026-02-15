package org.example.finance.domain.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;
import java.util.UUID;

public final class Category {
    private final UUID id;
    private final OperationType type;
    private final String name;

    @JsonCreator
    public Category(
            @JsonProperty("id") UUID id,
            @JsonProperty("type") OperationType type,
            @JsonProperty("name") String name
    ) {
        this.id = Objects.requireNonNull(id, "id is required");
        this.type = Objects.requireNonNull(type, "type is required");
        this.name = validateName(name);
    }

    public UUID getId() {
        return id;
    }

    public OperationType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public Category rename(String newName) {
        return new Category(id, type, newName);
    }

    public Category withType(OperationType newType) {
        return new Category(id, newType, name);
    }

    private static String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name must not be blank");
        }
        return name;
    }
}
