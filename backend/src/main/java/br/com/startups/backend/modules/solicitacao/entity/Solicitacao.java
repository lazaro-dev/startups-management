package br.com.startups.backend.modules.solicitacao.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.Formula;

import br.com.startups.backend.common.lookup.LookupEntity;
import br.com.startups.backend.modules.projeto.entity.Projeto;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Pedido de suporte de uma startup para um projeto. */
@Getter
@Setter
@Entity
@Table(name = "SOLICITACAO", indexes = {
        @Index(name = "IDX_SOLICITACAO_SCCDESC", columnList = "SCCDESC"),
        @Index(name = "IDX_SOLICITACAO_PROJETO", columnList = "SCNCGEN, SCNCGPJ"),
        @Index(name = "IDX_SOLICITACAO_SCDDATA", columnList = "SCDDATA")
})
@AttributeOverride(name = "code", column = @Column(name = "SCNCODG", nullable = false, columnDefinition = "NUMERIC(5)"))
@AttributeOverride(name = "description", column = @Column(name = "SCCDESC", length = 30, nullable = false))
public class Solicitacao extends LookupEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns(
            value = {
                    @JoinColumn(name = "SCNCGEN", referencedColumnName = "PJNCGEN",
                            nullable = false, columnDefinition = "NUMERIC(5)"),
                    @JoinColumn(name = "SCNCGPJ", referencedColumnName = "PJNCODG",
                            nullable = false, columnDefinition = "NUMERIC(3)")
            },
            foreignKey = @ForeignKey(name = "FK_SOLICITACAO_PROJETO"))
    private Projeto projeto;

    @Column(name = "SCDDATA", nullable = false)
    private LocalDateTime date;

    @Column(name = "SCMOBS", columnDefinition = "TEXT")
    private String notes;

    /** Campo calculado: quantos atendimentos a solicitação já teve. */
    @Formula("(select count(*) from AGENDASOLICITACAO a where a.ASNCGSC = SCNCODG)")
    private int attendanceCount;
}
