package com.consultapet.petcare.pet.application.exception;

public class PetNaoEncontradoException extends RuntimeException {
    public PetNaoEncontradoException(String message) {
        super(message);
    }
}
