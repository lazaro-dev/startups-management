package br.com.startups.backend.modules.fase.entity;

import br.com.startups.backend.common.lookup.LookupEntity;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "FASE", indexes = @Index(name = "IDX_FASE_FSCDESC", columnList = "FSCDESC"))
@AttributeOverride(name = "code", column = @Column(name = "FSNCODG", nullable = false, columnDefinition = "NUMERIC(2)"))
@AttributeOverride(name = "description", column = @Column(name = "FSCDESC", length = 30, nullable = false))
public class Fase extends LookupEntity {

    /** Posição da fase na evolução do projeto, independente do código. */
    @Column(name = "FSNORD", nullable = false, columnDefinition = "NUMERIC(2)")
    private Integer position;

    @Column(name = "FSMOBS", columnDefinition = "TEXT")
    private String criteria;
}
