package br.com.startups.backend.modules.entidade.dto;

import jakarta.validation.constraints.NotNull;

/** @param responsibleCode responsável pela startup; só no papel Startup */
public record EntidadeRelacaoRequestDTO(

        @NotNull(message = "O papel é obrigatório.")
        Integer relationCode,

        Integer responsibleCode

) {
}
