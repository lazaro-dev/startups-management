package br.com.startups.backend.modules.cidade.dto;

import br.com.startups.backend.modules.cidade.entity.Cidade;

/** @param id chave completa, usada na URL. Ex.: "PE-1" */
public record CidadeDTO(
        String id,
        String uf,
        Integer code,
        String description,
        Integer districtCount) {

    public static CidadeDTO from(Cidade cidade) {
        return new CidadeDTO(
                cidade.getId().toString(),
                cidade.getId().uf(),
                cidade.getId().code(),
                cidade.getDescription(),
                cidade.getDistrictCount());
    }
}
