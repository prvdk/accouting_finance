package org.example.finance.domain.repository;

import org.example.finance.domain.model.Operation;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OperationRepository {
    Operation save(Operation operation);

    Optional<Operation> findById(UUID id);

    List<Operation> findAll();

    List<Operation> findByDateRange(LocalDate fromInclusive, LocalDate toInclusive);

    boolean deleteById(UUID id);

    void clear();

    void saveAll(Collection<Operation> operations);
}
