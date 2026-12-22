package br.com.startups.backend.common.report;

/**
 * Coluna de um relatório.
 *
 * @param field nome da coluna no resultado da consulta SQL (o alias do SELECT)
 * @param width largura relativa às demais colunas
 */
public record ReportColumn(String header, String field, float width, ReportFormat format) {

    public static ReportColumn text(String header, String field, float width) {
        return new ReportColumn(header, field, width, ReportFormat.TEXT);
    }

    public static ReportColumn of(String header, String field, float width, ReportFormat format) {
        return new ReportColumn(header, field, width, format);
    }
}
