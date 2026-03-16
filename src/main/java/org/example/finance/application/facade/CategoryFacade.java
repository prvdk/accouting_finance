package org.example.finance.application.facade;

import org.example.finance.domain.model.Category;
import org.example.finance.domain.model.OperationType;

import java.util.List;
import java.util.UUID;

public interface CategoryFacade {
    Category create(OperationType type, String name);

    Category update(UUID categoryId, OperationType type, String newName);

    boolean delete(UUID categoryId);

    Category getById(UUID categoryId);

    List<Category> getAll();
}
