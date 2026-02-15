package org.example.finance.application;

import org.example.finance.domain.model.BankAccount;
import org.example.finance.domain.model.Category;
import org.example.finance.domain.model.Operation;

import java.util.ArrayList;
import java.util.List;

public class FinanceDataSnapshot {
    private List<BankAccount> accounts = new ArrayList<>();
    private List<Category> categories = new ArrayList<>();
    private List<Operation> operations = new ArrayList<>();

    public FinanceDataSnapshot() {
    }

    public FinanceDataSnapshot(List<BankAccount> accounts, List<Category> categories, List<Operation> operations) {
        this.accounts = accounts;
        this.categories = categories;
        this.operations = operations;
    }

    public List<BankAccount> getAccounts() {
        return accounts;
    }

    public void setAccounts(List<BankAccount> accounts) {
        this.accounts = accounts;
    }

    public List<Category> getCategories() {
        return categories;
    }

    public void setCategories(List<Category> categories) {
        this.categories = categories;
    }

    public List<Operation> getOperations() {
        return operations;
    }

    public void setOperations(List<Operation> operations) {
        this.operations = operations;
    }
}
