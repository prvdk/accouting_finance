package org.example.finance.application.command.impl;

import org.example.finance.application.command.Command;
import org.example.finance.application.facade.CategoryFacade;
import org.example.finance.domain.model.Category;
import org.example.finance.domain.model.OperationType;

import java.util.UUID;

public record UpdateCategoryCommand(
        CategoryFacade facade,
        UUID categoryId,
        OperationType type,
        String newName
) implements Command<Category> {
    @Override
    public String name() {
        return "update-category";
    }

    @Override
    public Category execute() {
        return facade.update(categoryId, type, newName);
    }
}
