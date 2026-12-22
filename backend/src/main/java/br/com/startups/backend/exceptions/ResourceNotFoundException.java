package br.com.startups.backend.exceptions;

/** Registro inexistente (HTTP 404). */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
