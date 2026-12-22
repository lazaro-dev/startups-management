package br.com.startups.backend.modules.bairro.entity;

import br.com.startups.backend.modules.cidade.entity.Cidade;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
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

@Getter
@Setter
@Entity
@Table(name = "BAIRRO", indexes = {
        @Index(name = "IDX_BAIRRO_BRCDESC", columnList = "BRCDESC"),
        @Index(name = "IDX_BAIRRO_CIDADE_BRCDESC", columnList = "BRCUF, BRNCGCD, BRCDESC")
})
public class Bairro {

    @EmbeddedId
    private BairroId id;

    /** As colunas já fazem parte da chave; por isso aqui elas são só de leitura. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns(
            value = {
                    @JoinColumn(name = "BRCUF", referencedColumnName = "CDCUF",
                            insertable = false, updatable = false, columnDefinition = "CHAR(2)"),
                    @JoinColumn(name = "BRNCGCD", referencedColumnName = "CDNCODG",
                            insertable = false, updatable = false, columnDefinition = "NUMERIC(4)")
            },
            foreignKey = @ForeignKey(name = "FK_BAIRRO_CIDADE"))
    private Cidade cidade;

    @Column(name = "BRCDESC", length = 50, nullable = false)
    private String description;
}
