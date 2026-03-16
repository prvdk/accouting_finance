package org.example.finance.domain.factory.impl;

import org.example.finance.domain.factory.CategoryFactory;
import org.example.finance.domain.model.Category;
import org.example.finance.domain.model.OperationType;

import java.util.UUID;

public final class DefaultCategoryFactory implements CategoryFactory {
    @Override
    public Category create(OperationType type, String name) {
        return new Category(UUID.randomUUID(), type, name);
    }
}
