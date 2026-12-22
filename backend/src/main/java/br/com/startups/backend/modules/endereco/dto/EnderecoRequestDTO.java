package br.com.startups.backend.modules.endereco.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EnderecoRequestDTO(

        @NotNull(message = "A entidade é obrigatória.")
        Integer entityCode,

        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 50, message = "A descrição deve ter no máximo 50 caracteres.")
        String description,

        @NotBlank(message = "O CEP é obrigatório.")
        @Pattern(regexp = "\\d{5}-?\\d{3}", message = "O CEP deve ter 8 dígitos.")
        String cep,

        @Size(max = 10, message = "O número deve ter no máximo 10 caracteres.")
        String number,

        @Size(max = 100, message = "O complemento deve ter no máximo 100 caracteres.")
        String complement,

        String notes

) {
}
