package br.com.startups.backend.modules.logradouro.dto;

import br.com.startups.backend.modules.bairro.entity.Bairro;
import br.com.startups.backend.modules.logradouro.entity.Logradouro;

public record LogradouroDTO(
        String cep,
        Integer typeCode,
        String typeDescription,
        String description,
        String uf,
        Integer cityCode,
        String cityDescription,
        Integer districtCode,
        String districtDescription) {

    public static LogradouroDTO from(Logradouro logradouro) {
        Bairro bairro = logradouro.getBairro();

        return new LogradouroDTO(
                logradouro.getCep(),
                logradouro.getTipo().getCode(),
                logradouro.getTipo().getDescription(),
                logradouro.getDescription(),
                bairro.getId().uf(),
                bairro.getId().cityCode(),
                bairro.getCidade().getDescription(),
                bairro.getId().code(),
                bairro.getDescription());
    }
}
