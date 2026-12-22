package br.com.startups.backend.exceptions;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

/** @param errors mensagens por campo, presentes apenas em falhas de validação */
public record ErrorResponse(
        int status,
        String message,
        @JsonInclude(JsonInclude.Include.NON_EMPTY) Map<String, String> errors) {

    public ErrorResponse(int status, String message) {
        this(status, message, Map.of());
    }
}
