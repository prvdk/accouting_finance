package org.example.finance.domain.factory;

import org.example.finance.domain.model.Category;
import org.example.finance.domain.model.OperationType;

public interface CategoryFactory {
    Category create(OperationType type, String name);
}
