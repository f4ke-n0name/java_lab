package com.f4ken0name.github.exceptions;

public class OwnerNotFoundException extends RuntimeException {
    public OwnerNotFoundException(Long id) {
        super("Owner not found with ID: " + id);
    }

    public OwnerNotFoundException(String message) {
        super(message);
    }
}