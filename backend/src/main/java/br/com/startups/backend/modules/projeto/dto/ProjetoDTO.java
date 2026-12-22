package br.com.startups.backend.modules.projeto.dto;

import java.time.LocalDate;

import br.com.startups.backend.modules.projeto.entity.Projeto;

/**
 * @param id                  chave completa, usada na URL. Ex.: "10-1"
 * @param currentPhaseCode    fase do histórico mais recente (campo calculado)
 */
public record ProjetoDTO(
        String id,
        Integer startupCode,
        String startupName,
        String segmentDescription,
        Integer code,
        String description,
        LocalDate date,
        String notes,
        Integer currentPhaseCode,
        String currentPhaseDescription,
        int historyCount,
        int requestCount) {

    public static ProjetoDTO from(Projeto projeto) {
        var startup = projeto.getStartup();
        var segmento = startup.getSegmento();

        return new ProjetoDTO(
                projeto.getId().toString(),
                projeto.getId().startupCode(),
                startup.getDescription(),
                segmento == null ? null : segmento.getDescription(),
                projeto.getId().code(),
                projeto.getDescription(),
                projeto.getDate(),
                projeto.getNotes(),
                projeto.getCurrentPhaseCode(),
                projeto.getCurrentPhaseDescription(),
                projeto.getHistoryCount(),
                projeto.getRequestCount());
    }
}
