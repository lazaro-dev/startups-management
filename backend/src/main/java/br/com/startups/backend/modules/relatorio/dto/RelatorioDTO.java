package br.com.startups.backend.modules.relatorio.dto;

import br.com.startups.backend.common.report.ReportDefinition;

/** @param sql a consulta que gera o relatório, exibida na tela */
public record RelatorioDTO(String id, String title, String description, String sql) {

    public static RelatorioDTO from(ReportDefinition definition) {
        return new RelatorioDTO(definition.id(), definition.title(), definition.description(), definition.sql().strip());
    }
}
