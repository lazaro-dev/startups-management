package br.com.startups.backend.common.lookup;

import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

/**
 * Cadastro básico: código numérico e descrição. Cada tabela tem seu próprio prefixo de coluna, então
 * a entidade concreta informa os nomes com {@code @AttributeOverride}.
 */
@Getter
@Setter
@MappedSuperclass
public abstract class LookupEntity {

    @Id
    private Integer code;

    private String description;
}
