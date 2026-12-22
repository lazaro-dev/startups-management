package br.com.startups.backend.modules.relacao.entity;

import br.com.startups.backend.common.lookup.LookupEntity;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "RELACAO", indexes = @Index(name = "IDX_RELACAO_RECDESC", columnList = "RECDESC"))
@AttributeOverride(name = "code", column = @Column(name = "RENCODG", nullable = false, columnDefinition = "NUMERIC(2)"))
@AttributeOverride(name = "description", column = @Column(name = "RECDESC", length = 20, nullable = false))
public class Relacao extends LookupEntity {
}
