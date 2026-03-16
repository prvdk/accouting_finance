package org.example.finance.application.command.impl;

import org.example.finance.application.command.Command;
import org.example.finance.application.facade.CategoryFacade;
import org.example.finance.domain.model.Category;
import org.example.finance.domain.model.OperationType;

public record CreateCategoryCommand(
        CategoryFacade facade,
        OperationType type,
        String name
) implements Command<Category> {
    @Override
    public String name() {
        return "create-category";
    }

    @Override
    public Category execute() {
        return facade.create(type, name);
    }
}
