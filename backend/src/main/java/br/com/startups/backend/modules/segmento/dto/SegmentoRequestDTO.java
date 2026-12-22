package br.com.startups.backend.modules.segmento.dto;

import br.com.startups.backend.common.lookup.LookupRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SegmentoRequestDTO(

        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 30, message = "A descrição deve ter no máximo 30 caracteres.")
        String description

) implements LookupRequest {
}
