package br.com.startups.backend.modules.entidade.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record EntidadeRelacaoId(

        @Column(name = "ERNCGRE", nullable = false, columnDefinition = "NUMERIC(3)")
        Integer relationCode,

        @Column(name = "ERNCGEN", nullable = false, columnDefinition = "NUMERIC(5)")
        Integer entityCode

) implements Serializable {
}
