package org.example.finance.infrastructure.repository;

import org.example.finance.domain.model.BankAccount;
import org.example.finance.domain.repository.BankAccountRepository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class InMemoryBankAccountRepository implements BankAccountRepository {
    private final ConcurrentMap<UUID, BankAccount> storage = new ConcurrentHashMap<>();

    @Override
    public BankAccount save(BankAccount account) {
        storage.put(account.getId(), account);
        return account;
    }

    @Override
    public Optional<BankAccount> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<BankAccount> findAll() {
        return new ArrayList<>(storage.values());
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
    public void saveAll(Collection<BankAccount> accounts) {
        for (BankAccount account : accounts) {
            save(account);
        }
    }
}
