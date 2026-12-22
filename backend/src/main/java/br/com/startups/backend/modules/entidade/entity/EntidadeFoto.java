package br.com.startups.backend.modules.entidade.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Foto da entidade (coluna ENOFOTO de ENTIDADE). Fica fora de {@link Entidade} para que as listagens
 * não carreguem as imagens. Só altera registros existentes; quem cria a linha é {@link Entidade}.
 */
@Getter
@Setter
@Entity
@Table(name = "ENTIDADE")
public class EntidadeFoto {

    @Id
    @Column(name = "ENNCODG", nullable = false, columnDefinition = "NUMERIC(5)")
    private Integer code;

    @Column(name = "ENOFOTO", columnDefinition = "BYTEA")
    private byte[] photo;
}
