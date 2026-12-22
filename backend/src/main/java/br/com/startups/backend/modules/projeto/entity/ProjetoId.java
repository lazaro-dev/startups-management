package br.com.startups.backend.modules.projeto.entity;

import java.io.Serializable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Chave de PROJETO: o código é sequencial por startup. Na URL fica no formato "10-1". */
@Embeddable
public record ProjetoId(

        @Column(name = "PJNCGEN", nullable = false, columnDefinition = "NUMERIC(5)")
        Integer startupCode,

        @Column(name = "PJNCODG", nullable = false, columnDefinition = "NUMERIC(3)")
        Integer code

) implements Serializable {

    private static final Pattern FORMAT = Pattern.compile("(\\d{1,5})-(\\d{1,3})");

    public static ProjetoId from(String text) {
        Matcher matcher = FORMAT.matcher(text);

        if (!matcher.matches()) {
            throw new IllegalArgumentException("Código de projeto inválido: " + text);
        }

        return new ProjetoId(Integer.valueOf(matcher.group(1)), Integer.valueOf(matcher.group(2)));
    }

    @Override
    public String toString() {
        return startupCode + "-" + code;
    }
}
