package br.com.startups.backend.modules.contato.entity;

import java.util.Map;

import org.hibernate.annotations.Check;

import br.com.startups.backend.modules.endereco.entity.Endereco;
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

/** Contato telefônico de um endereço da entidade. */
@Getter
@Setter
@Entity
@Table(name = "CONTATO", indexes = @Index(name = "IDX_CONTATO_CTCNUMR", columnList = "CTCNUMR"))
@Check(name = "CK_CONTATO_TIPO", constraints = "CTCTIPO IN ('F', 'W', 'X', 'M')")
public class Contato {

    /** Tipos do modelo: fone, WhatsApp, fax e modem. */
    public static final Map<String, String> TIPOS = Map.of("F", "Fone", "W", "WhatsApp", "X", "Fax", "M", "Modem");

    @EmbeddedId
    private ContatoId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns(
            value = {
                    @JoinColumn(name = "CTNCGEN", referencedColumnName = "EDNCGEN",
                            insertable = false, updatable = false, columnDefinition = "NUMERIC(5)"),
                    @JoinColumn(name = "CTNCGED", referencedColumnName = "EDNCODG",
                            insertable = false, updatable = false, columnDefinition = "NUMERIC(4)")
            },
            foreignKey = @ForeignKey(name = "FK_CONTATO_ENDERECO"))
    private Endereco endereco;

    @Column(name = "CTCDESC", length = 30, nullable = false)
    private String description;

    /** Só os dígitos (DDD + número); a máscara é aplicada na tela. */
    @Column(name = "CTCNUMR", length = 11, nullable = false)
    private String number;

    @Column(name = "CTCTIPO", nullable = false, columnDefinition = "CHAR(1)")
    private String type;

    @Column(name = "CTCOBS", length = 100)
    private String obs;

    @Column(name = "CTMOBS", columnDefinition = "TEXT")
    private String notes;
}
