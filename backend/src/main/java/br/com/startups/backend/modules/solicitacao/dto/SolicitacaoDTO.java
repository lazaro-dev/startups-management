package br.com.startups.backend.modules.solicitacao.dto;

import java.time.LocalDateTime;

import br.com.startups.backend.modules.solicitacao.entity.Solicitacao;

/** @param status campo calculado: "Atendida" se já teve atendimento, senão "Pendente" */
public record SolicitacaoDTO(
        Integer code,
        String description,
        Integer startupCode,
        String startupName,
        Integer projectCode,
        String projectDescription,
        LocalDateTime date,
        String notes,
        int attendanceCount,
        String status) {

    public static SolicitacaoDTO from(Solicitacao solicitacao) {
        var projeto = solicitacao.getProjeto();

        return new SolicitacaoDTO(
                solicitacao.getCode(),
                solicitacao.getDescription(),
                projeto.getId().startupCode(),
                projeto.getStartup().getDescription(),
                projeto.getId().code(),
                projeto.getDescription(),
                solicitacao.getDate(),
                solicitacao.getNotes(),
                solicitacao.getAttendanceCount(),
                solicitacao.getAttendanceCount() > 0 ? "Atendida" : "Pendente");
    }
}
