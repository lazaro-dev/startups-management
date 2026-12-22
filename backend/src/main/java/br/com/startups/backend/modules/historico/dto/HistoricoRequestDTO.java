package br.com.startups.backend.modules.historico.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

/**
 * @param date        momento da avaliação; vazio usa o momento atual
 * @param analystCode analista (papel 07), opcional
 */
public record HistoricoRequestDTO(

        @NotNull(message = "A startup é obrigatória.")
        Integer startupCode,

        @NotNull(message = "O projeto é obrigatório.")
        Integer projectCode,

        LocalDateTime date,

        @NotNull(message = "A fase é obrigatória.")
        Integer phaseCode,

        String notes,

        Integer analystCode

) {
}
