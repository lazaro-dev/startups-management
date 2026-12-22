package br.com.startups.backend.modules.email.entity;

import java.io.Serializable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Chave de EMAIL. No modelo o código é alfanumérico de 2 posições (EMNCODG A2); o sistema o gera
 * como sequencial com dois dígitos ("01", "02"...). Na URL fica no formato "13-01".
 */
@Embeddable
public record EmailId(

        @Column(name = "EMNCGEN", nullable = false, columnDefinition = "NUMERIC(5)")
        Integer entityCode,

        @Column(name = "EMNCODG", nullable = false, columnDefinition = "CHAR(2)")
        String code

) implements Serializable {

    private static final Pattern FORMAT = Pattern.compile("(\\d{1,5})-([0-9A-Za-z]{1,2})");

    public static EmailId from(String text) {
        Matcher matcher = FORMAT.matcher(text);

        if (!matcher.matches()) {
            throw new IllegalArgumentException("Código de e-mail inválido: " + text);
        }

        return new EmailId(Integer.valueOf(matcher.group(1)), matcher.group(2));
    }

    @Override
    public String toString() {
        return entityCode + "-" + code;
    }
}
