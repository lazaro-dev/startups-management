package br.com.startups.backend.modules.entidade.dto;

import java.time.LocalDate;

import br.com.startups.backend.common.lookup.LookupRequest;
import br.com.startups.backend.common.validation.Cnpj;
import br.com.startups.backend.common.validation.Cpf;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Os campos de pessoa física e os de pessoa jurídica são ignorados quando não correspondem ao tipo.
 *
 * @param login    sem login, a entidade não acessa o sistema
 * @param password nova senha; vazia mantém a atual
 */
public record EntidadeRequestDTO(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 45, message = "O nome deve ter no máximo 45 caracteres.")
        String description,

        @NotBlank(message = "O tipo é obrigatório.")
        @Pattern(regexp = "[FJfj]", message = "O tipo deve ser F (física) ou J (jurídica).")
        String type,

        @Cpf
        String cpf,

        @Size(max = 15, message = "O RG deve ter no máximo 15 caracteres.")
        String rg,

        @Cnpj
        String cnpj,

        @Size(max = 20, message = "A inscrição estadual deve ter no máximo 20 caracteres.")
        String stateRegistration,

        @Size(max = 60, message = "A razão social deve ter no máximo 60 caracteres.")
        String corporateName,

        @Size(max = 20, message = "O apelido deve ter no máximo 20 caracteres.")
        String nickname,

        @Pattern(regexp = "[MFmf]?", message = "O sexo deve ser M ou F.")
        String sex,

        @PastOrPresent(message = "A data de nascimento não pode estar no futuro.")
        LocalDate birthDate,

        Integer segmentCode,

        @Pattern(regexp = "[A-Za-z0-9._-]{3,30}|", message = "O login deve ter de 3 a 30 letras, números, ponto, hífen ou sublinhado.")
        String login,

        @Pattern(regexp = "(?s).{6,72}|", message = "A senha deve ter de 6 a 72 caracteres.")
        String password

) implements LookupRequest {
}
