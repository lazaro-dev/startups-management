package br.com.startups.backend.modules.estado.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "ESTADO", indexes = @Index(name = "IDX_ESTADO_ESCDESC", columnList = "ESCDESC"))
public class Estado {

    @Id
    @Column(name = "ESCUF", length = 2, nullable = false, columnDefinition = "CHAR(2)")
    private String uf;

    @Column(name = "ESCDESC", length = 40, nullable = false)
    private String description;
}
