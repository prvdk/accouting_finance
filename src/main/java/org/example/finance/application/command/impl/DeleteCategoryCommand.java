package org.example.finance.application.command.impl;

import org.example.finance.application.command.Command;
import org.example.finance.application.facade.CategoryFacade;

import java.util.UUID;

public record DeleteCategoryCommand(
        CategoryFacade facade,
        UUID categoryId
) implements Command<Boolean> {
    @Override
    public String name() {
        return "delete-category";
    }

    @Override
    public Boolean execute() {
        return facade.delete(categoryId);
    }
}
