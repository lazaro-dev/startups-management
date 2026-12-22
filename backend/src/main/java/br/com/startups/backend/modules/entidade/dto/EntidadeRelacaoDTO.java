package br.com.startups.backend.modules.entidade.dto;

import java.time.LocalDateTime;

import br.com.startups.backend.modules.entidade.entity.Entidade;
import br.com.startups.backend.modules.entidade.entity.EntidadeRelacao;

public record EntidadeRelacaoDTO(
        Integer relationCode,
        String relationDescription,
        LocalDateTime startDate,
        LocalDateTime cancelDate,
        boolean active,
        Integer responsibleCode,
        String responsibleName) {

    public static EntidadeRelacaoDTO from(EntidadeRelacao relacao) {
        Entidade responsible = relacao.getResponsible();

        return new EntidadeRelacaoDTO(
                relacao.getId().relationCode(),
                relacao.getRelacao().getDescription(),
                relacao.getStartDate(),
                relacao.getCancelDate(),
                relacao.isActive(),
                responsible == null ? null : responsible.getCode(),
                responsible == null ? null : responsible.getDescription());
    }
}
