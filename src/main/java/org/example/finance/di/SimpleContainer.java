package org.example.finance.di;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public final class SimpleContainer {
    private final Map<Class<?>, Function<SimpleContainer, ?>> factories = new HashMap<>();
    private final Map<Class<?>, Object> singletons = new HashMap<>();

    public <T> void registerSingleton(Class<T> type, Function<SimpleContainer, T> factory) {
        factories.put(type, factory);
    }

    public <T> T resolve(Class<T> type) {
        Objects.requireNonNull(type, "type is required");

        Object existing = singletons.get(type);
        if (existing != null) {
            return type.cast(existing);
        }

        Function<SimpleContainer, ?> factory = factories.get(type);
        if (factory == null) {
            throw new IllegalStateException("Dependency is not registered: " + type.getName());
        }

        Object created = factory.apply(this);
        singletons.put(type, created);
        return type.cast(created);
    }
}
