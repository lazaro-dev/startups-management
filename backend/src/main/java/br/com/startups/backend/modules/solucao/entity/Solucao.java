package br.com.startups.backend.modules.solucao.entity;

import br.com.startups.backend.common.lookup.LookupEntity;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "SOLUCAO", indexes = @Index(name = "IDX_SOLUCAO_SLCDESC", columnList = "SLCDESC"))
@AttributeOverride(name = "code", column = @Column(name = "SLNCODG", nullable = false, columnDefinition = "NUMERIC(2)"))
@AttributeOverride(name = "description", column = @Column(name = "SLCDESC", length = 30, nullable = false))
public class Solucao extends LookupEntity {
}
