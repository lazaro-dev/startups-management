package br.com.startups.backend.modules.bairro.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BairroRequestDTO(

        @NotBlank(message = "O estado é obrigatório.")
        @Pattern(regexp = "[a-zA-Z]{2}", message = "O estado deve ser informado pela UF, com 2 letras.")
        String uf,

        @NotNull(message = "A cidade é obrigatória.")
        Integer cityCode,

        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 50, message = "A descrição deve ter no máximo 50 caracteres.")
        String description

) {
}
