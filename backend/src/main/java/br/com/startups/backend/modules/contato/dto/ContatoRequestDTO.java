package br.com.startups.backend.modules.contato.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ContatoRequestDTO(

        @NotNull(message = "A entidade é obrigatória.")
        Integer entityCode,

        @NotNull(message = "O endereço é obrigatório.")
        Integer addressCode,

        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 30, message = "A descrição deve ter no máximo 30 caracteres.")
        String description,

        @NotBlank(message = "O número é obrigatório.")
        @Pattern(regexp = "\\D*(\\d\\D*){10,11}", message = "O número deve ter DDD e 8 ou 9 dígitos.")
        String number,

        @NotBlank(message = "O tipo é obrigatório.")
        @Pattern(regexp = "[FWXMfwxm]", message = "O tipo deve ser F (fone), W (WhatsApp), X (fax) ou M (modem).")
        String type,

        @Size(max = 100, message = "A observação deve ter no máximo 100 caracteres.")
        String obs,

        String notes

) {
}
