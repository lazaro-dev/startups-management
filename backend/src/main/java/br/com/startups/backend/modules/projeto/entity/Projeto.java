package br.com.startups.backend.modules.projeto.entity;

import java.time.LocalDate;

import org.hibernate.annotations.Formula;

import br.com.startups.backend.modules.entidade.entity.Entidade;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Projeto de uma startup (entidade com o papel 02). A fase atual vem da view VW_PROJETO_FASE_ATUAL
 * (data.sql): é a fase do histórico mais recente do projeto.
 */
@Getter
@Setter
@Entity
@Table(name = "PROJETO", indexes = {
        @Index(name = "IDX_PROJETO_PJCDESC", columnList = "PJCDESC"),
        @Index(name = "IDX_PROJETO_PJDDATA", columnList = "PJDDATA")
})
public class Projeto {

    @EmbeddedId
    private ProjetoId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "PJNCGEN", insertable = false, updatable = false, columnDefinition = "NUMERIC(5)",
            foreignKey = @ForeignKey(name = "FK_PROJETO_ENTIDADE"))
    private Entidade startup;

    @Column(name = "PJCDESC", length = 30, nullable = false)
    private String description;

    @Column(name = "PJDDATA", nullable = false)
    private LocalDate date;

    @Column(name = "PJMOBS", columnDefinition = "TEXT")
    private String notes;

    /** Campo calculado (view): código da fase atual, ou nulo se ainda não houver histórico. */
    @Formula("(select v.FSNCODG from VW_PROJETO_FASE_ATUAL v where v.PJNCGEN = PJNCGEN and v.PJNCODG = PJNCODG)")
    private Integer currentPhaseCode;

    @Formula("(select v.FSCDESC from VW_PROJETO_FASE_ATUAL v where v.PJNCGEN = PJNCGEN and v.PJNCODG = PJNCODG)")
    private String currentPhaseDescription;

    /** Campo calculado: quantidade de avaliações no histórico. */
    @Formula("(select count(*) from HISTORICO h where h.HTNCGEN = PJNCGEN and h.HTNCGPJ = PJNCODG)")
    private int historyCount;

    /** Campo calculado: quantidade de solicitações de suporte. */
    @Formula("(select count(*) from SOLICITACAO s where s.SCNCGEN = PJNCGEN and s.SCNCGPJ = PJNCODG)")
    private int requestCount;
}
