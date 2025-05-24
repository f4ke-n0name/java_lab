package com.f4ken0name.github.petservice.exceptions;

public class PetNotFoundException extends RuntimeException {
    public PetNotFoundException(Long id) {
        super("Pet not found with ID: " + id);
    }

    public PetNotFoundException(String message) {
        super(message);
    }
}