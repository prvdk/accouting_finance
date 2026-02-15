package org.example.finance.application;

public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }
}
