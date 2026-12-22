package br.com.startups.backend.modules.logradouro.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LogradouroRequestDTO(

        @NotBlank(message = "O CEP é obrigatório.")
        @Pattern(regexp = "\\d{5}-?\\d{3}", message = "O CEP deve ter 8 dígitos.")
        String cep,

        @NotNull(message = "O tipo de logradouro é obrigatório.")
        Integer typeCode,

        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 50, message = "A descrição deve ter no máximo 50 caracteres.")
        String description,

        @NotBlank(message = "O estado é obrigatório.")
        @Pattern(regexp = "[a-zA-Z]{2}", message = "O estado deve ser informado pela UF, com 2 letras.")
        String uf,

        @NotNull(message = "A cidade é obrigatória.")
        Integer cityCode,

        @NotNull(message = "O bairro é obrigatório.")
        Integer districtCode

) {
}
