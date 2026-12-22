package br.com.startups.backend.modules.endereco.entity;

import org.hibernate.annotations.Formula;

import br.com.startups.backend.modules.entidade.entity.Entidade;
import br.com.startups.backend.modules.logradouro.entity.Logradouro;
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

/** Endereço de uma entidade (1 entidade para N endereços). A rua, o bairro e a cidade vêm do CEP. */
@Getter
@Setter
@Entity
@Table(name = "ENDERECO", indexes = {
        @Index(name = "IDX_ENDERECO_EDCCEP", columnList = "EDCCEP"),
        @Index(name = "IDX_ENDERECO_EDCDESC", columnList = "EDCDESC")
})
public class Endereco {

    @EmbeddedId
    private EnderecoId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "EDNCGEN", insertable = false, updatable = false, columnDefinition = "NUMERIC(5)",
            foreignKey = @ForeignKey(name = "FK_ENDERECO_ENTIDADE"))
    private Entidade entidade;

    @Column(name = "EDCDESC", length = 50, nullable = false)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "EDCCEP", nullable = false, columnDefinition = "CHAR(8)",
            foreignKey = @ForeignKey(name = "FK_ENDERECO_LOGRADOURO"))
    private Logradouro logradouro;

    @Column(name = "EDCNUMR", length = 10)
    private String number;

    /** Complemento curto (EDCOBS). */
    @Column(name = "EDCOBS", length = 100)
    private String complement;

    @Column(name = "EDMOBS", columnDefinition = "TEXT")
    private String notes;

    /** Campo calculado: quantidade de contatos do endereço. */
    @Formula("(select count(*) from CONTATO c where c.CTNCGEN = EDNCGEN and c.CTNCGED = EDNCODG)")
    private int contactCount;
}
