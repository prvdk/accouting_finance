package org.example.finance.application.command;

public interface Command<T> {
    String name();

    T execute();
}
