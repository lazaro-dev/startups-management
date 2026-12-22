package br.com.startups.backend.modules.atendimento.entity;

import java.time.LocalDateTime;

import br.com.startups.backend.modules.agenda.entity.Agenda;
import br.com.startups.backend.modules.entidade.entity.Entidade;
import br.com.startups.backend.modules.solicitacao.entity.Solicitacao;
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

/** AGENDASOLICITACAO: atendimento de uma solicitação por meio de uma agenda, registrado por um analista. */
@Getter
@Setter
@Entity
@Table(name = "AGENDASOLICITACAO", indexes = {
        @Index(name = "IDX_AGENDASOLICITACAO_ASNCGAG", columnList = "ASNCGAG"),
        @Index(name = "IDX_AGENDASOLICITACAO_ASNCGEN", columnList = "ASNCGEN")
})
public class Atendimento {

    @EmbeddedId
    private AtendimentoId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ASNCGSC", insertable = false, updatable = false, columnDefinition = "NUMERIC(5)",
            foreignKey = @ForeignKey(name = "FK_AGENDASOLICITACAO_SOLICITACAO"))
    private Solicitacao solicitacao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ASNCGAG", nullable = false, columnDefinition = "NUMERIC(5)",
            foreignKey = @ForeignKey(name = "FK_AGENDASOLICITACAO_AGENDA"))
    private Agenda agenda;

    /** Analista que registrou (papel 07). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ASNCGEN", nullable = false, columnDefinition = "NUMERIC(5)",
            foreignKey = @ForeignKey(name = "FK_AGENDASOLICITACAO_ENTIDADE"))
    private Entidade analyst;

    /** Resultado obtido (ASMOBS). */
    @Column(name = "ASMOBS", columnDefinition = "TEXT")
    private String result;

    @Column(name = "ASDDATA", nullable = false)
    private LocalDateTime date;
}
