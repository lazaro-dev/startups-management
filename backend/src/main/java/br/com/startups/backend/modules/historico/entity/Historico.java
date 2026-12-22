package br.com.startups.backend.modules.historico.entity;

import java.time.LocalDateTime;

import br.com.startups.backend.modules.entidade.entity.Entidade;
import br.com.startups.backend.modules.fase.entity.Fase;
import br.com.startups.backend.modules.projeto.entity.Projeto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Avaliação de um projeto em uma fase. O registro mais recente define a fase atual do projeto. */
@Getter
@Setter
@Entity
@Table(name = "HISTORICO", indexes = {
        @Index(name = "IDX_HISTORICO_PROJETO_DATA", columnList = "HTNCGEN, HTNCGPJ, HTDDATA"),
        @Index(name = "IDX_HISTORICO_HTNCGFS", columnList = "HTNCGFS"),
        @Index(name = "IDX_HISTORICO_HTNC2EN", columnList = "HTNC2EN")
})
public class Historico {

    @Id
    @Column(name = "HTNCODG", nullable = false, columnDefinition = "NUMERIC(5)")
    private Integer code;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns(
            value = {
                    @JoinColumn(name = "HTNCGEN", referencedColumnName = "PJNCGEN",
                            nullable = false, columnDefinition = "NUMERIC(5)"),
                    @JoinColumn(name = "HTNCGPJ", referencedColumnName = "PJNCODG",
                            nullable = false, columnDefinition = "NUMERIC(3)")
            },
            foreignKey = @ForeignKey(name = "FK_HISTORICO_PROJETO"))
    private Projeto projeto;

    @Column(name = "HTDDATA", nullable = false)
    private LocalDateTime date;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "HTNCGFS", nullable = false, columnDefinition = "NUMERIC(2)",
            foreignKey = @ForeignKey(name = "FK_HISTORICO_FASE"))
    private Fase fase;

    @Column(name = "HTMOBS", columnDefinition = "TEXT")
    private String notes;

    /** Analista/consultor que avaliou (papel 07). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "HTNC2EN", columnDefinition = "NUMERIC(5)",
            foreignKey = @ForeignKey(name = "FK_HISTORICO_ENTIDADE_ANALISTA"))
    private Entidade analyst;
}
