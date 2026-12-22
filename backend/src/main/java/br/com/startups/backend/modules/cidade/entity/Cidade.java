package br.com.startups.backend.modules.cidade.entity;

import org.hibernate.annotations.Formula;

import br.com.startups.backend.modules.estado.entity.Estado;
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

@Getter
@Setter
@Entity
@Table(name = "CIDADE", indexes = {
        @Index(name = "IDX_CIDADE_CDCDESC", columnList = "CDCDESC"),
        @Index(name = "IDX_CIDADE_UF_CDCDESC", columnList = "CDCUF, CDCDESC")
})
public class Cidade {

    @EmbeddedId
    private CidadeId id;

    /** A coluna já faz parte da chave; por isso aqui ela é só de leitura. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "CDCUF",
            insertable = false,
            updatable = false,
            columnDefinition = "CHAR(2)",
            foreignKey = @ForeignKey(name = "FK_CIDADE_ESTADO"))
    private Estado estado;

    @Column(name = "CDCDESC", length = 50, nullable = false)
    private String description;

    /** Campo calculado pelo banco a cada consulta; não existe como coluna. */
    @Formula("(select count(*) from BAIRRO b where b.BRCUF = CDCUF and b.BRNCGCD = CDNCODG)")
    private Integer districtCount = 0;
}
