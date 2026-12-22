package br.com.startups.backend.modules.entidade.entity;

import java.time.LocalDateTime;

import br.com.startups.backend.modules.relacao.entity.Relacao;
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

/** Papel de uma entidade. O cancelamento não apaga o registro: o papel fica ativo enquanto ERDCANC é nulo. */
@Getter
@Setter
@Entity
@Table(name = "ENTIDADERELACAO", indexes = {
        @Index(name = "IDX_ENTIDADERELACAO_ERNCGEN", columnList = "ERNCGEN"),
        @Index(name = "IDX_ENTIDADERELACAO_ERNC2EN", columnList = "ERNC2EN")
})
public class EntidadeRelacao {

    @EmbeddedId
    private EntidadeRelacaoId id;

    /** As colunas das associações abaixo já fazem parte da chave; por isso são só de leitura. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "ERNCGRE",
            insertable = false,
            updatable = false,
            columnDefinition = "NUMERIC(3)",
            foreignKey = @ForeignKey(name = "FK_ENTIDADERELACAO_RELACAO"))
    private Relacao relacao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "ERNCGEN",
            insertable = false,
            updatable = false,
            columnDefinition = "NUMERIC(5)",
            foreignKey = @ForeignKey(name = "FK_ENTIDADERELACAO_ENTIDADE"))
    private Entidade entidade;

    @Column(name = "ERDDATA", nullable = false)
    private LocalDateTime startDate;

    /** Responsável pela startup: só no papel Startup, e deve ter o papel Responsável ativo. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "ERNC2EN",
            columnDefinition = "NUMERIC(5)",
            foreignKey = @ForeignKey(name = "FK_ENTIDADERELACAO_RESPONSAVEL"))
    private Entidade responsible;

    @Column(name = "ERDCANC")
    private LocalDateTime cancelDate;

    public boolean isActive() {
        return cancelDate == null;
    }
}
