package org.example.finance.domain.repository;

import org.example.finance.domain.model.Category;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository {
    Category save(Category category);

    Optional<Category> findById(UUID id);

    List<Category> findAll();

    boolean deleteById(UUID id);

    void clear();

    void saveAll(Collection<Category> categories);
}
