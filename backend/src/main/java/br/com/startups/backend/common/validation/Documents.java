package br.com.startups.backend.common.validation;

import java.util.Locale;

/** Normalização e dígitos verificadores de CPF e CNPJ (inclusive o CNPJ alfanumérico). */
public final class Documents {

    private static final int[] CNPJ_WEIGHTS = { 6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2 };

    private Documents() {
    }

    /** Remove a máscara. Ex.: "529.982.247-25" vira "52998224725". */
    public static String unmask(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.replaceAll("[\\s./-]", "").toUpperCase(Locale.ROOT);
    }

    public static boolean isValidCpf(String value) {
        String cpf = unmask(value);

        if (cpf == null || !cpf.matches("\\d{11}") || cpf.chars().distinct().count() == 1) {
            return false;
        }

        return cpf.charAt(9) - '0' == cpfDigit(cpf, 9) && cpf.charAt(10) - '0' == cpfDigit(cpf, 10);
    }

    /** A partir de julho de 2026 o CNPJ pode ter letras nas 12 primeiras posições. */
    public static boolean isValidCnpj(String value) {
        String cnpj = unmask(value);

        if (cnpj == null || !cnpj.matches("[0-9A-Z]{12}\\d{2}") || cnpj.chars().distinct().count() == 1) {
            return false;
        }

        return cnpj.charAt(12) - '0' == cnpjDigit(cnpj, 12) && cnpj.charAt(13) - '0' == cnpjDigit(cnpj, 13);
    }

    private static int cpfDigit(String cpf, int length) {
        int sum = 0;

        for (int i = 0; i < length; i++) {
            sum += (cpf.charAt(i) - '0') * (length + 1 - i);
        }

        int rest = sum * 10 % 11;
        return rest == 10 ? 0 : rest;
    }

    /** Cada caractere vale seu código ASCII menos 48: os dígitos valem 0 a 9, e as letras, 17 a 42. */
    private static int cnpjDigit(String cnpj, int length) {
        int sum = 0;
        int offset = CNPJ_WEIGHTS.length - length;

        for (int i = 0; i < length; i++) {
            sum += (cnpj.charAt(i) - '0') * CNPJ_WEIGHTS[offset + i];
        }

        int rest = sum % 11;
        return rest < 2 ? 0 : 11 - rest;
    }
}
