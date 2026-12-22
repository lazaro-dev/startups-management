package br.com.startups.backend.modules.historico.dto;

import java.time.LocalDateTime;

import br.com.startups.backend.modules.historico.entity.Historico;

public record HistoricoDTO(
        Integer code,
        Integer startupCode,
        String startupName,
        Integer projectCode,
        String projectDescription,
        LocalDateTime date,
        Integer phaseCode,
        String phaseDescription,
        String notes,
        Integer analystCode,
        String analystName) {

    public static HistoricoDTO from(Historico historico) {
        var projeto = historico.getProjeto();
        var analyst = historico.getAnalyst();

        return new HistoricoDTO(
                historico.getCode(),
                projeto.getId().startupCode(),
                projeto.getStartup().getDescription(),
                projeto.getId().code(),
                projeto.getDescription(),
                historico.getDate(),
                historico.getFase().getCode(),
                historico.getFase().getDescription(),
                historico.getNotes(),
                analyst == null ? null : analyst.getCode(),
                analyst == null ? null : analyst.getDescription());
    }
}
