package br.com.startups.backend.modules.endereco.entity;

import java.io.Serializable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Chave de ENDERECO: o código é sequencial por entidade. Na URL fica no formato "2-1". */
@Embeddable
public record EnderecoId(

        @Column(name = "EDNCGEN", nullable = false, columnDefinition = "NUMERIC(5)")
        Integer entityCode,

        @Column(name = "EDNCODG", nullable = false, columnDefinition = "NUMERIC(4)")
        Integer code

) implements Serializable {

    private static final Pattern FORMAT = Pattern.compile("(\\d{1,5})-(\\d{1,4})");

    public static EnderecoId from(String text) {
        Matcher matcher = FORMAT.matcher(text);

        if (!matcher.matches()) {
            throw new IllegalArgumentException("Código de endereço inválido: " + text);
        }

        return new EnderecoId(Integer.valueOf(matcher.group(1)), Integer.valueOf(matcher.group(2)));
    }

    @Override
    public String toString() {
        return entityCode + "-" + code;
    }
}
