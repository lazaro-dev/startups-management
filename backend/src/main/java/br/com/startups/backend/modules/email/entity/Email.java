package br.com.startups.backend.modules.email.entity;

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
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "EMAIL",
        indexes = @Index(name = "IDX_EMAIL_EMCDESC", columnList = "EMCDESC"),
        uniqueConstraints = @UniqueConstraint(name = "UK_EMAIL_ENTIDADE_EMCDESC", columnNames = { "EMNCGEN", "EMCDESC" }))
public class Email {

    @EmbeddedId
    private EmailId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "EMNCGEN", insertable = false, updatable = false, columnDefinition = "NUMERIC(5)",
            foreignKey = @ForeignKey(name = "FK_EMAIL_ENTIDADE"))
    private Entidade entidade;

    /** O endereço de e-mail (EMCDESC), em minúsculas. */
    @Column(name = "EMCDESC", length = 50, nullable = false)
    private String address;
}
