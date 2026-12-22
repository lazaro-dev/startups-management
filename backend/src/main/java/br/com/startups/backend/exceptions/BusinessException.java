package br.com.startups.backend.exceptions;

/** Dados que violam uma regra de negócio (HTTP 400). */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
