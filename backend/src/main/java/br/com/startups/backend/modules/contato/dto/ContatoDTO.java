package br.com.startups.backend.modules.contato.dto;

import br.com.startups.backend.modules.contato.entity.Contato;

/** @param id chave completa, usada na URL. Ex.: "2-1-1" */
public record ContatoDTO(
        String id,
        Integer entityCode,
        String entityName,
        Integer addressCode,
        String addressDescription,
        Integer code,
        String description,
        String number,
        String type,
        String typeLabel,
        String obs,
        String notes) {

    public static ContatoDTO from(Contato contato) {
        var endereco = contato.getEndereco();

        return new ContatoDTO(
                contato.getId().toString(),
                contato.getId().entityCode(),
                endereco.getEntidade().getDescription(),
                contato.getId().addressCode(),
                endereco.getDescription(),
                contato.getId().code(),
                contato.getDescription(),
                contato.getNumber(),
                contato.getType(),
                Contato.TIPOS.get(contato.getType()),
                contato.getObs(),
                contato.getNotes());
    }
}
