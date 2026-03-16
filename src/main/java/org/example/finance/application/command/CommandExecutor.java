package org.example.finance.application.command;

public interface CommandExecutor {
    <T> T execute(Command<T> command);
}
