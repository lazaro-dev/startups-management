package br.com.startups.backend.modules.fase.dto;

import br.com.startups.backend.common.lookup.LookupRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FaseRequestDTO(

        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 30, message = "A descrição deve ter no máximo 30 caracteres.")
        String description,

        @NotNull(message = "A ordem é obrigatória.")
        @Min(value = 1, message = "A ordem deve ser maior que zero.")
        @Max(value = 99, message = "A ordem deve ter no máximo 2 dígitos.")
        Integer position,

        String criteria

) implements LookupRequest {
}
