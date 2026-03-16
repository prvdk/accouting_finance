package org.example.finance.application.facade.impl;

import org.example.finance.application.CategoryService;
import org.example.finance.application.facade.CategoryFacade;
import org.example.finance.domain.model.Category;
import org.example.finance.domain.model.OperationType;

import java.util.List;
import java.util.UUID;

public final class DefaultCategoryFacade implements CategoryFacade {
    private final CategoryService categoryService;

    public DefaultCategoryFacade(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Override
    public Category create(OperationType type, String name) {
        return categoryService.create(type, name);
    }

    @Override
    public Category update(UUID categoryId, OperationType type, String newName) {
        return categoryService.update(categoryId, type, newName);
    }

    @Override
    public boolean delete(UUID categoryId) {
        return categoryService.delete(categoryId);
    }

    @Override
    public Category getById(UUID categoryId) {
        return categoryService.getById(categoryId);
    }

    @Override
    public List<Category> getAll() {
        return categoryService.getAll();
    }
}
