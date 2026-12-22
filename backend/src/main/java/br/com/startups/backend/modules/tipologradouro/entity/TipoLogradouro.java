package br.com.startups.backend.modules.tipologradouro.entity;

import br.com.startups.backend.common.lookup.LookupEntity;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "TIPOLOGRADOURO", indexes = @Index(name = "IDX_TIPOLOGRADOURO_TLCDESC", columnList = "TLCDESC"))
@AttributeOverride(name = "code", column = @Column(name = "TLNCODG", nullable = false, columnDefinition = "NUMERIC(3)"))
@AttributeOverride(name = "description", column = @Column(name = "TLCDESC", length = 40, nullable = false))
public class TipoLogradouro extends LookupEntity {
}
