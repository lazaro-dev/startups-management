package br.com.startups.backend.modules.tipologradouro.dto;

import br.com.startups.backend.common.lookup.LookupRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TipoLogradouroRequestDTO(

        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 40, message = "A descrição deve ter no máximo 40 caracteres.")
        String description

) implements LookupRequest {
}
