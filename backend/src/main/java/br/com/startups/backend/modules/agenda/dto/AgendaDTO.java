package br.com.startups.backend.modules.agenda.dto;

import java.time.LocalDate;

import br.com.startups.backend.modules.agenda.entity.Agenda;

/** @param status campo calculado pelo período: Prevista, Em andamento, Encerrada ou Sem data */
public record AgendaDTO(
        Integer code,
        String description,
        Integer solutionCode,
        String solutionDescription,
        LocalDate startDate,
        LocalDate endDate,
        String notes,
        String status,
        int attendanceCount) {

    public static AgendaDTO from(Agenda agenda) {
        return new AgendaDTO(
                agenda.getCode(),
                agenda.getDescription(),
                agenda.getSolucao().getCode(),
                agenda.getSolucao().getDescription(),
                agenda.getStartDate(),
                agenda.getEndDate(),
                agenda.getNotes(),
                statusOf(agenda.getStartDate(), agenda.getEndDate(), LocalDate.now()),
                agenda.getAttendanceCount());
    }

    static String statusOf(LocalDate start, LocalDate end, LocalDate today) {
        if (start == null && end == null) {
            return "Sem data";
        }
        if (start != null && today.isBefore(start)) {
            return "Prevista";
        }
        return end == null || !today.isAfter(end) ? "Em andamento" : "Encerrada";
    }
}
