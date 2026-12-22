package br.com.startups.backend.modules.logradouro.entity;

import br.com.startups.backend.modules.bairro.entity.Bairro;
import br.com.startups.backend.modules.tipologradouro.entity.TipoLogradouro;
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

@Getter
@Setter
@Entity
@Table(name = "LOGRADOURO", indexes = {
        @Index(name = "IDX_LOGRADOURO_LGCDESC", columnList = "LGCDESC"),
        @Index(name = "IDX_LOGRADOURO_BAIRRO", columnList = "LGCUF, LGNCGCD, LGNCGBR"),
        @Index(name = "IDX_LOGRADOURO_TIPO", columnList = "LGNCGTL")
})
public class Logradouro {

    /** Somente os 8 dígitos; a máscara é aplicada na tela. */
    @Id
    @Column(name = "LGCCEP", length = 8, nullable = false, columnDefinition = "CHAR(8)")
    private String cep;

    @Column(name = "LGCDESC", length = 50, nullable = false)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns(
            value = {
                    @JoinColumn(name = "LGCUF", referencedColumnName = "BRCUF",
                            nullable = false, columnDefinition = "CHAR(2)"),
                    @JoinColumn(name = "LGNCGCD", referencedColumnName = "BRNCGCD",
                            nullable = false, columnDefinition = "NUMERIC(4)"),
                    @JoinColumn(name = "LGNCGBR", referencedColumnName = "BRNCODG",
                            nullable = false, columnDefinition = "NUMERIC(5)")
            },
            foreignKey = @ForeignKey(name = "FK_LOGRADOURO_BAIRRO"))
    private Bairro bairro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "LGNCGTL",
            nullable = false,
            columnDefinition = "NUMERIC(3)",
            foreignKey = @ForeignKey(name = "FK_LOGRADOURO_TIPOLOGRADOURO"))
    private TipoLogradouro tipo;
}
