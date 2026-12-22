package br.com.startups.backend.modules.atendimento.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

/** @param date momento do atendimento; vazio usa o momento atual */
public record AtendimentoRequestDTO(

        @NotNull(message = "A solicitação é obrigatória.")
        Integer requestCode,

        @NotNull(message = "A agenda é obrigatória.")
        Integer agendaCode,

        @NotNull(message = "O analista é obrigatório.")
        Integer analystCode,

        String result,

        LocalDateTime date

) {
}
