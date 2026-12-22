package br.com.startups.backend.modules.contato.entity;

import java.io.Serializable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import br.com.startups.backend.modules.endereco.entity.EnderecoId;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Chave de CONTATO: o código é sequencial por endereço. Na URL fica no formato "2-1-1". */
@Embeddable
public record ContatoId(

        @Column(name = "CTNCGEN", nullable = false, columnDefinition = "NUMERIC(5)")
        Integer entityCode,

        @Column(name = "CTNCGED", nullable = false, columnDefinition = "NUMERIC(4)")
        Integer addressCode,

        @Column(name = "CTNCODG", nullable = false, columnDefinition = "NUMERIC(2)")
        Integer code

) implements Serializable {

    private static final Pattern FORMAT = Pattern.compile("(\\d{1,5})-(\\d{1,4})-(\\d{1,2})");

    public static ContatoId from(String text) {
        Matcher matcher = FORMAT.matcher(text);

        if (!matcher.matches()) {
            throw new IllegalArgumentException("Código de contato inválido: " + text);
        }

        return new ContatoId(
                Integer.valueOf(matcher.group(1)),
                Integer.valueOf(matcher.group(2)),
                Integer.valueOf(matcher.group(3)));
    }

    public EnderecoId enderecoId() {
        return new EnderecoId(entityCode, addressCode);
    }

    @Override
    public String toString() {
        return entityCode + "-" + addressCode + "-" + code;
    }
}
