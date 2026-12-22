package br.com.startups.backend.modules.relacao.dto;

import br.com.startups.backend.common.lookup.LookupRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RelacaoRequestDTO(

        @NotNull(message = "O código é obrigatório.")
        @Min(value = 1, message = "O código deve ser maior que zero.")
        @Max(value = 99, message = "O código deve ter no máximo 2 dígitos.")
        Integer code,

        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 20, message = "A descrição deve ter no máximo 20 caracteres.")
        String description

) implements LookupRequest {
}
