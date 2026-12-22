package br.com.startups.backend.common.report;

import java.util.List;

/**
 * Um relatório é uma consulta SQL mais a forma de exibir o resultado. Para criar um relatório novo,
 * basta declarar uma definição; o {@link PdfReportRenderer} gera o PDF de qualquer uma.
 *
 * @param id      identificador usado na URL. Ex.: "projetos"
 * @param sql     consulta executada como está (sem parâmetros do usuário)
 * @param groupBy campo que agrupa as linhas sob um título (opcional)
 */
public record ReportDefinition(
        String id,
        String title,
        String description,
        String sql,
        List<ReportColumn> columns,
        String groupBy,
        boolean landscape) {
}
