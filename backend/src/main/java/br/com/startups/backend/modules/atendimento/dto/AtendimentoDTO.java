package br.com.startups.backend.modules.atendimento.dto;

import java.time.LocalDateTime;

import br.com.startups.backend.modules.atendimento.entity.Atendimento;

/** @param id chave completa, usada na URL. Ex.: "2-1" */
public record AtendimentoDTO(
        String id,
        Integer requestCode,
        String requestDescription,
        String startupName,
        String projectDescription,
        Integer code,
        Integer agendaCode,
        String agendaDescription,
        String solutionDescription,
        Integer analystCode,
        String analystName,
        String result,
        LocalDateTime date) {

    public static AtendimentoDTO from(Atendimento atendimento) {
        var solicitacao = atendimento.getSolicitacao();
        var projeto = solicitacao.getProjeto();
        var agenda = atendimento.getAgenda();

        return new AtendimentoDTO(
                atendimento.getId().toString(),
                atendimento.getId().requestCode(),
                solicitacao.getDescription(),
                projeto.getStartup().getDescription(),
                projeto.getDescription(),
                atendimento.getId().code(),
                agenda.getCode(),
                agenda.getDescription(),
                agenda.getSolucao().getDescription(),
                atendimento.getAnalyst().getCode(),
                atendimento.getAnalyst().getDescription(),
                atendimento.getResult(),
                atendimento.getDate());
    }
}
