package br.com.startups.backend.modules.endereco.dto;

import br.com.startups.backend.modules.endereco.entity.Endereco;
import br.com.startups.backend.modules.logradouro.entity.Logradouro;

/**
 * @param id          chave completa, usada na URL. Ex.: "2-1"
 * @param fullAddress campo calculado: endereço por extenso, montado a partir do CEP
 */
public record EnderecoDTO(
        String id,
        Integer entityCode,
        String entityName,
        Integer code,
        String description,
        String cep,
        String street,
        String number,
        String complement,
        String district,
        String city,
        String uf,
        String notes,
        String fullAddress,
        int contactCount) {

    public static EnderecoDTO from(Endereco endereco) {
        Logradouro logradouro = endereco.getLogradouro();
        var bairro = logradouro.getBairro();
        String street = logradouro.getTipo().getDescription() + " " + logradouro.getDescription();

        StringBuilder full = new StringBuilder(street);
        if (endereco.getNumber() != null) {
            full.append(", ").append(endereco.getNumber());
        }
        if (endereco.getComplement() != null) {
            full.append(" - ").append(endereco.getComplement());
        }
        full.append(" - ").append(bairro.getDescription())
                .append(", ").append(bairro.getCidade().getDescription())
                .append("/").append(bairro.getId().uf());

        return new EnderecoDTO(
                endereco.getId().toString(),
                endereco.getId().entityCode(),
                endereco.getEntidade().getDescription(),
                endereco.getId().code(),
                endereco.getDescription(),
                logradouro.getCep(),
                street,
                endereco.getNumber(),
                endereco.getComplement(),
                bairro.getDescription(),
                bairro.getCidade().getDescription(),
                bairro.getId().uf(),
                endereco.getNotes(),
                full.toString(),
                endereco.getContactCount());
    }
}
