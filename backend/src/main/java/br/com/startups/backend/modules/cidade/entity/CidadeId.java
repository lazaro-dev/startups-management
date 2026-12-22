package br.com.startups.backend.modules.cidade.entity;

import java.io.Serializable;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Chave de CIDADE: o código é sequencial por UF. Na URL e nas mensagens fica no formato "PE-1". */
@Embeddable
public record CidadeId(

        @Column(name = "CDCUF", length = 2, nullable = false, columnDefinition = "CHAR(2)")
        String uf,

        @Column(name = "CDNCODG", nullable = false, columnDefinition = "NUMERIC(4)")
        Integer code

) implements Serializable {

    private static final Pattern FORMAT = Pattern.compile("([a-zA-Z]{2})-(\\d{1,4})");

    public CidadeId {
        uf = uf == null ? null : uf.toUpperCase(Locale.ROOT);
    }

    public static CidadeId from(String text) {
        Matcher matcher = FORMAT.matcher(text);

        if (!matcher.matches()) {
            throw new IllegalArgumentException("Código de cidade inválido: " + text);
        }

        return new CidadeId(matcher.group(1), Integer.valueOf(matcher.group(2)));
    }

    @Override
    public String toString() {
        return uf + "-" + code;
    }
}
