package br.com.startups.backend.modules.projeto.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** @param date início do projeto; vazio usa a data de hoje */
public record ProjetoRequestDTO(

        @NotNull(message = "A startup é obrigatória.")
        Integer startupCode,

        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 30, message = "A descrição deve ter no máximo 30 caracteres.")
        String description,

        LocalDate date,

        String notes

) {
}
