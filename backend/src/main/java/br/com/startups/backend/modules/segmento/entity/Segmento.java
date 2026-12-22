package br.com.startups.backend.modules.segmento.entity;

import br.com.startups.backend.common.lookup.LookupEntity;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "SEGMENTO", indexes = @Index(name = "IDX_SEGMENTO_SGCDESC", columnList = "SGCDESC"))
@AttributeOverride(name = "code", column = @Column(name = "SGNCODG", nullable = false, columnDefinition = "NUMERIC(2)"))
@AttributeOverride(name = "description", column = @Column(name = "SGCDESC", length = 30, nullable = false))
public class Segmento extends LookupEntity {
}
