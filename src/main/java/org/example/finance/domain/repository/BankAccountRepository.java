package org.example.finance.domain.repository;

import org.example.finance.domain.model.BankAccount;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BankAccountRepository {
    BankAccount save(BankAccount account);

    Optional<BankAccount> findById(UUID id);

    List<BankAccount> findAll();

    boolean deleteById(UUID id);

    void clear();

    void saveAll(Collection<BankAccount> accounts);
}
