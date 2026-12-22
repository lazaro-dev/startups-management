package br.com.startups.backend.exceptions;

/** Usuário autenticado, mas sem permissão para a operação (HTTP 403). */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
