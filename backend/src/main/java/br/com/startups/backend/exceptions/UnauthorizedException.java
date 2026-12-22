package br.com.startups.backend.exceptions;

/** Falta de autenticação ou credenciais inválidas (HTTP 401). */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
