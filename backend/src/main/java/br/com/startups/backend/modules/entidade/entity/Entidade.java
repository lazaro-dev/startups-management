package br.com.startups.backend.modules.entidade.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.hibernate.annotations.Check;
import org.hibernate.annotations.Formula;

import br.com.startups.backend.common.lookup.LookupEntity;
import br.com.startups.backend.modules.segmento.entity.Segmento;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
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

/**
 * Pessoa física ou jurídica. O que a entidade é no sistema (usuário, startup...) vem dos papéis em
 * ENTIDADERELACAO. A foto fica na mesma tabela, mas é lida à parte por {@link EntidadeFoto}.
 */
@Getter
@Setter
@Entity
@Table(
        name = "ENTIDADE",
        indexes = {
                @Index(name = "IDX_ENTIDADE_ENCDESC", columnList = "ENCDESC"),
                @Index(name = "IDX_ENTIDADE_ENCAPEL", columnList = "ENCAPEL"),
                @Index(name = "IDX_ENTIDADE_ENNCGSG", columnList = "ENNCGSG")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "UK_ENTIDADE_ENCCPF", columnNames = "ENCCPF"),
                @UniqueConstraint(name = "UK_ENTIDADE_ENCCNPJ", columnNames = "ENCCNPJ"),
                @UniqueConstraint(name = "UK_ENTIDADE_ENCLOGN", columnNames = "ENCLOGN")
        })
@Check(name = "CK_ENTIDADE_TIPO_SEXO",
        constraints = "ENCTIPO IN ('F', 'J') AND (ENCSEXO IS NULL OR ENCSEXO IN ('M', 'F'))")
@AttributeOverride(name = "code", column = @Column(name = "ENNCODG", nullable = false, columnDefinition = "NUMERIC(5)"))
@AttributeOverride(name = "description", column = @Column(name = "ENCDESC", length = 45, nullable = false))
public class Entidade extends LookupEntity {

    public static final String PESSOA_FISICA = "F";
    public static final String PESSOA_JURIDICA = "J";

    @Column(name = "ENCTIPO", nullable = false, columnDefinition = "CHAR(1)")
    private String type;

    @Column(name = "ENCCPF", columnDefinition = "CHAR(11)")
    private String cpf;

    @Column(name = "ENCRG", length = 15)
    private String rg;

    @Column(name = "ENCCNPJ", columnDefinition = "CHAR(14)")
    private String cnpj;

    @Column(name = "ENCIE", length = 20)
    private String stateRegistration;

    @Column(name = "ENCRZSC", length = 60)
    private String corporateName;

    @Column(name = "ENCAPEL", length = 20)
    private String nickname;

    @Column(name = "ENCSEXO", columnDefinition = "CHAR(1)")
    private String sex;

    @Column(name = "ENDNASC")
    private LocalDate birthDate;

    @Column(name = "ENDCADT", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Login (adição ao modelo). Só entra quem tem o papel Usuário ou Administrador do Sistema ativo. */
    @Column(name = "ENCLOGN", length = 30)
    private String login;

    /** Hash BCrypt da senha. Nunca sai da API. */
    @Column(name = "ENCPSWD", length = 60)
    private String passwordHash;

    /** Quem cadastrou: o usuário logado no momento da inclusão. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "ENNCADT",
            updatable = false,
            columnDefinition = "NUMERIC(5)",
            foreignKey = @ForeignKey(name = "FK_ENTIDADE_ENTIDADE_CADASTRO"))
    private Entidade createdBy;

    /** Segmento de atuação, usado pelas startups (adição ao modelo, ver docs/modelo-de-dados.md). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "ENNCGSG",
            columnDefinition = "NUMERIC(2)",
            foreignKey = @ForeignKey(name = "FK_ENTIDADE_SEGMENTO"))
    private Segmento segmento;

    /** Campo calculado: evita trazer a imagem só para saber se ela existe. */
    @Formula("(ENOFOTO IS NOT NULL)")
    private boolean hasPhoto;

    /** Campo calculado: papéis ativos, em ordem de código. */
    @Formula("""
            (select string_agg(r.RECDESC, ', ' order by r.RENCODG)
             from ENTIDADERELACAO er, RELACAO r
             where r.RENCODG = er.ERNCGRE and er.ERNCGEN = ENNCODG and er.ERDCANC is null)""")
    private String activeRoles;
}
