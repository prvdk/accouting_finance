package org.example.finance.application.impl;

import org.example.finance.application.CategoryService;
import org.example.finance.application.DomainException;
import org.example.finance.domain.factory.CategoryFactory;
import org.example.finance.domain.model.Category;
import org.example.finance.domain.model.OperationType;
import org.example.finance.domain.repository.CategoryRepository;
import org.example.finance.domain.repository.OperationRepository;

import java.util.List;
import java.util.UUID;

public final class DefaultCategoryService implements CategoryService {
    private final CategoryRepository categoryRepository;
    private final OperationRepository operationRepository;
    private final CategoryFactory categoryFactory;

    public DefaultCategoryService(
            CategoryRepository categoryRepository,
            OperationRepository operationRepository,
            CategoryFactory categoryFactory
    ) {
        this.categoryRepository = categoryRepository;
        this.operationRepository = operationRepository;
        this.categoryFactory = categoryFactory;
    }

    @Override
    public Category create(OperationType type, String name) {
        Category category = categoryFactory.create(type, name);
        return categoryRepository.save(category);
    }

    @Override
    public Category update(UUID categoryId, OperationType type, String newName) {
        Category existing = getById(categoryId);

        boolean hasLinkedOps = operationRepository.findAll().stream()
                .anyMatch(op -> op.getCategoryId().equals(categoryId));
        if (hasLinkedOps && existing.getType() != type) {
            throw new DomainException("Cannot change category type while operations are linked: " + categoryId);
        }

        Category updated = existing.withType(type).rename(newName);
        return categoryRepository.save(updated);
    }

    @Override
    public boolean delete(UUID categoryId) {
        boolean hasOperations = operationRepository.findAll().stream()
                .anyMatch(operation -> operation.getCategoryId().equals(categoryId));
        if (hasOperations) {
            throw new DomainException("Cannot delete category with linked operations: " + categoryId);
        }
        return categoryRepository.deleteById(categoryId);
    }

    @Override
    public Category getById(UUID categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new DomainException("Category not found: " + categoryId));
    }

    @Override
    public List<Category> getAll() {
        return categoryRepository.findAll();
    }
}
