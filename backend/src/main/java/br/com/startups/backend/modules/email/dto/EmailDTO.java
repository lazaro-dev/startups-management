package br.com.startups.backend.modules.email.dto;

import br.com.startups.backend.modules.email.entity.Email;

/** @param id chave completa, usada na URL. Ex.: "13-01" */
public record EmailDTO(String id, Integer entityCode, String entityName, String code, String address) {

    public static EmailDTO from(Email email) {
        return new EmailDTO(
                email.getId().toString(),
                email.getId().entityCode(),
                email.getEntidade().getDescription(),
                email.getId().code(),
                email.getAddress());
    }
}
