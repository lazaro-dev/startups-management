package br.com.startups.backend.modules.agenda.entity;

import java.time.LocalDate;

import org.hibernate.annotations.Check;
import org.hibernate.annotations.Formula;

import br.com.startups.backend.common.lookup.LookupEntity;
import br.com.startups.backend.modules.solucao.entity.Solucao;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Oferta de uma solução (curso, mentoria...) em um período. */
@Getter
@Setter
@Entity
@Table(name = "AGENDA", indexes = {
        @Index(name = "IDX_AGENDA_AGCDESC", columnList = "AGCDESC"),
        @Index(name = "IDX_AGENDA_AGNCGSL", columnList = "AGNCGSL"),
        @Index(name = "IDX_AGENDA_AGDINIC", columnList = "AGDINIC")
})
@Check(name = "CK_AGENDA_PERIODO", constraints = "AGDINIC IS NULL OR AGDFINL IS NULL OR AGDFINL >= AGDINIC")
@AttributeOverride(name = "code", column = @Column(name = "AGNCODG", nullable = false, columnDefinition = "NUMERIC(5)"))
@AttributeOverride(name = "description", column = @Column(name = "AGCDESC", length = 50, nullable = false))
public class Agenda extends LookupEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "AGNCGSL", nullable = false, columnDefinition = "NUMERIC(2)",
            foreignKey = @ForeignKey(name = "FK_AGENDA_SOLUCAO"))
    private Solucao solucao;

    @Column(name = "AGDINIC")
    private LocalDate startDate;

    @Column(name = "AGDFINL")
    private LocalDate endDate;

    @Column(name = "AGMOBS", columnDefinition = "TEXT")
    private String notes;

    /** Campo calculado: atendimentos de solicitações feitos nesta agenda. */
    @Formula("(select count(*) from AGENDASOLICITACAO a where a.ASNCGAG = AGNCODG)")
    private int attendanceCount;
}
