package br.com.startups.backend.modules.bairro.entity;

import java.io.Serializable;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import br.com.startups.backend.modules.cidade.entity.CidadeId;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Chave de BAIRRO: o código é sequencial por cidade. Na URL e nas mensagens fica no formato "PE-1-3". */
@Embeddable
public record BairroId(

        @Column(name = "BRCUF", length = 2, nullable = false, columnDefinition = "CHAR(2)")
        String uf,

        @Column(name = "BRNCGCD", nullable = false, columnDefinition = "NUMERIC(4)")
        Integer cityCode,

        @Column(name = "BRNCODG", nullable = false, columnDefinition = "NUMERIC(5)")
        Integer code

) implements Serializable {

    private static final Pattern FORMAT = Pattern.compile("([a-zA-Z]{2})-(\\d{1,4})-(\\d{1,5})");

    public BairroId {
        uf = uf == null ? null : uf.toUpperCase(Locale.ROOT);
    }

    public static BairroId from(String text) {
        Matcher matcher = FORMAT.matcher(text);

        if (!matcher.matches()) {
            throw new IllegalArgumentException("Código de bairro inválido: " + text);
        }

        return new BairroId(
                matcher.group(1),
                Integer.valueOf(matcher.group(2)),
                Integer.valueOf(matcher.group(3)));
    }

    public CidadeId cidadeId() {
        return new CidadeId(uf, cityCode);
    }

    @Override
    public String toString() {
        return uf + "-" + cityCode + "-" + code;
    }
}
