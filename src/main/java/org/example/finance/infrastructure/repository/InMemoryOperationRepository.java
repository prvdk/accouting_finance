package org.example.finance.infrastructure.repository;

import org.example.finance.domain.model.Operation;
import org.example.finance.domain.repository.OperationRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class InMemoryOperationRepository implements OperationRepository {
    private final ConcurrentMap<UUID, Operation> storage = new ConcurrentHashMap<>();

    @Override
    public Operation save(Operation operation) {
        storage.put(operation.getId(), operation);
        return operation;
    }

    @Override
    public Optional<Operation> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Operation> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(Operation::getDate).thenComparing(Operation::getId))
                .toList();
    }

    @Override
    public List<Operation> findByDateRange(LocalDate fromInclusive, LocalDate toInclusive) {
        return storage.values().stream()
                .filter(op -> !op.getDate().isBefore(fromInclusive) && !op.getDate().isAfter(toInclusive))
                .sorted(Comparator.comparing(Operation::getDate).thenComparing(Operation::getId))
                .toList();
    }

    @Override
    public boolean deleteById(UUID id) {
        return storage.remove(id) != null;
    }

    @Override
    public void clear() {
        storage.clear();
    }

    @Override
    public void saveAll(Collection<Operation> operations) {
        for (Operation operation : operations) {
            save(operation);
        }
    }
}
