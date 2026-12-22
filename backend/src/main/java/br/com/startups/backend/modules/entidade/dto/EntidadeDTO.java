package br.com.startups.backend.modules.entidade.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

import br.com.startups.backend.modules.entidade.entity.Entidade;

/**
 * @param age          campo calculado a partir da data de nascimento
 * @param activeRoles  descrições dos papéis ativos, separadas por vírgula
 * @param login        login de acesso; a senha nunca é devolvida
 */
public record EntidadeDTO(
        Integer code,
        String description,
        String type,
        String cpf,
        String rg,
        String cnpj,
        String stateRegistration,
        String corporateName,
        String nickname,
        String sex,
        LocalDate birthDate,
        Integer age,
        LocalDateTime createdAt,
        Integer segmentCode,
        String segmentDescription,
        boolean hasPhoto,
        String activeRoles,
        String login) {

    public static EntidadeDTO from(Entidade entidade) {
        LocalDate birthDate = entidade.getBirthDate();
        var segmento = entidade.getSegmento();

        return new EntidadeDTO(
                entidade.getCode(),
                entidade.getDescription(),
                entidade.getType(),
                entidade.getCpf(),
                entidade.getRg(),
                entidade.getCnpj(),
                entidade.getStateRegistration(),
                entidade.getCorporateName(),
                entidade.getNickname(),
                entidade.getSex(),
                birthDate,
                birthDate == null ? null : Period.between(birthDate, LocalDate.now()).getYears(),
                entidade.getCreatedAt(),
                segmento == null ? null : segmento.getCode(),
                segmento == null ? null : segmento.getDescription(),
                entidade.isHasPhoto(),
                entidade.getActiveRoles(),
                entidade.getLogin());
    }
}
