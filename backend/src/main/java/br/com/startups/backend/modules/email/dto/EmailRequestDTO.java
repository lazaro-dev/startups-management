package br.com.startups.backend.modules.email.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EmailRequestDTO(

        @NotNull(message = "A entidade é obrigatória.")
        Integer entityCode,

        @NotBlank(message = "O e-mail é obrigatório.")
        @Size(max = 50, message = "O e-mail deve ter no máximo 50 caracteres.")
        @Email(regexp = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+", message = "Informe um e-mail válido.")
        String address

) {
}
