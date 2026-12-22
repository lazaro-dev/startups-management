package br.com.startups.backend.exceptions;

/** Registro duplicado ou em uso (HTTP 409). */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
