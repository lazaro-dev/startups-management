package br.com.startups.backend.modules.solicitacao.dto;

import java.time.LocalDateTime;

import br.com.startups.backend.common.lookup.LookupRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** @param date momento do pedido; vazio usa o momento atual */
public record SolicitacaoRequestDTO(

        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 30, message = "A descrição deve ter no máximo 30 caracteres.")
        String description,

        @NotNull(message = "A startup é obrigatória.")
        Integer startupCode,

        @NotNull(message = "O projeto é obrigatório.")
        Integer projectCode,

        LocalDateTime date,

        String notes

) implements LookupRequest {
}
