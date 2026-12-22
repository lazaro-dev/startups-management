package br.com.startups.backend.modules.bairro.dto;

import br.com.startups.backend.modules.bairro.entity.Bairro;

/** @param id chave completa, usada na URL. Ex.: "PE-1-3" */
public record BairroDTO(
        String id,
        String uf,
        Integer cityCode,
        String cityDescription,
        Integer code,
        String description) {

    public static BairroDTO from(Bairro bairro) {
        return new BairroDTO(
                bairro.getId().toString(),
                bairro.getId().uf(),
                bairro.getId().cityCode(),
                bairro.getCidade().getDescription(),
                bairro.getId().code(),
                bairro.getDescription());
    }
}
