package br.com.startups.backend.modules.cidade.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CidadeRequestDTO(

        @NotBlank(message = "O estado é obrigatório.")
        @Pattern(regexp = "[a-zA-Z]{2}", message = "O estado deve ser informado pela UF, com 2 letras.")
        String uf,

        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 50, message = "A descrição deve ter no máximo 50 caracteres.")
        String description

) {
}
