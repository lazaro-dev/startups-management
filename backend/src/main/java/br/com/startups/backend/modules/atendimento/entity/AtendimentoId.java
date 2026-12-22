package br.com.startups.backend.modules.atendimento.entity;

import java.io.Serializable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Chave de AGENDASOLICITACAO: o código é sequencial por solicitação. Na URL fica como "2-1". */
@Embeddable
public record AtendimentoId(

        @Column(name = "ASNCGSC", nullable = false, columnDefinition = "NUMERIC(5)")
        Integer requestCode,

        @Column(name = "ASNCODG", nullable = false, columnDefinition = "NUMERIC(2)")
        Integer code

) implements Serializable {

    private static final Pattern FORMAT = Pattern.compile("(\\d{1,5})-(\\d{1,2})");

    public static AtendimentoId from(String text) {
        Matcher matcher = FORMAT.matcher(text);

        if (!matcher.matches()) {
            throw new IllegalArgumentException("Código de atendimento inválido: " + text);
        }

        return new AtendimentoId(Integer.valueOf(matcher.group(1)), Integer.valueOf(matcher.group(2)));
    }

    @Override
    public String toString() {
        return requestCode + "-" + code;
    }
}
