package br.com.startups.backend.modules.agenda.dto;

import java.time.LocalDate;

import br.com.startups.backend.common.lookup.LookupRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AgendaRequestDTO(

        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 50, message = "A descrição deve ter no máximo 50 caracteres.")
        String description,

        @NotNull(message = "A solução é obrigatória.")
        Integer solutionCode,

        LocalDate startDate,

        LocalDate endDate,

        String notes

) implements LookupRequest {
}
