package br.com.startups.backend.common.text;

/** Tratamento dos textos recebidos nas requisições. */
public final class Texts {

    private Texts() {
    }

    /** Texto sem espaços nas pontas; vazio vira {@code null}, para não gravar strings em branco. */
    public static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    /** Só os dígitos. Ex.: telefone ou CEP digitado com máscara. */
    public static String digits(String value) {
        return value == null ? null : value.replaceAll("\\D", "");
    }
}
