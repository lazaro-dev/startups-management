package br.com.startups.backend.modules.relatorio.service;

import static br.com.startups.backend.common.report.ReportColumn.of;
import static br.com.startups.backend.common.report.ReportColumn.text;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import br.com.startups.backend.common.report.ReportDefinition;
import br.com.startups.backend.common.report.ReportFormat;

/** Relatórios disponíveis. Cada um é uma consulta SQL; o PDF é gerado pelo mesmo renderizador. */
@Component
public class RelatorioCatalog {

    private final List<ReportDefinition> reports = List.of(

            new ReportDefinition(
                    "projetos",
                    "Projetos por startup",
                    "Projetos de cada startup, com a fase atual (view VW_PROJETO_FASE_ATUAL), as avaliações e as solicitações.",
                    """
                    SELECT E.ENCDESC AS STARTUP,
                           COALESCE(S.SGCDESC, 'Sem segmento') AS SEGMENTO,
                           P.PJNCODG AS CODIGO,
                           P.PJCDESC AS PROJETO,
                           P.PJDDATA AS INICIO,
                           COALESCE(V.FSCDESC, 'Sem avaliação') AS FASE_ATUAL,
                           V.HTDDATA AS ULTIMA_AVALIACAO,
                           (SELECT COUNT(*) FROM HISTORICO H
                             WHERE H.HTNCGEN = P.PJNCGEN AND H.HTNCGPJ = P.PJNCODG) AS AVALIACOES,
                           (SELECT COUNT(*) FROM SOLICITACAO SC
                             WHERE SC.SCNCGEN = P.PJNCGEN AND SC.SCNCGPJ = P.PJNCODG) AS SOLICITACOES
                      FROM PROJETO P
                      JOIN ENTIDADE E ON E.ENNCODG = P.PJNCGEN
                      LEFT JOIN SEGMENTO S ON S.SGNCODG = E.ENNCGSG
                      LEFT JOIN VW_PROJETO_FASE_ATUAL V ON V.PJNCGEN = P.PJNCGEN AND V.PJNCODG = P.PJNCODG
                     ORDER BY E.ENCDESC, P.PJNCODG
                    """,
                    List.of(
                            of("Cód.", "CODIGO", 0.6f, ReportFormat.NUMBER),
                            text("Projeto", "PROJETO", 3),
                            text("Segmento", "SEGMENTO", 1.6f),
                            of("Início", "INICIO", 1.2f, ReportFormat.DATE),
                            text("Fase atual", "FASE_ATUAL", 2),
                            of("Última avaliação", "ULTIMA_AVALIACAO", 1.6f, ReportFormat.DATE_TIME),
                            of("Avaliações", "AVALIACOES", 1, ReportFormat.NUMBER),
                            of("Solicitações", "SOLICITACOES", 1, ReportFormat.NUMBER)),
                    "STARTUP",
                    true),

            new ReportDefinition(
                    "solicitacoes",
                    "Solicitações e atendimentos",
                    "Pedidos de suporte das startups, com a situação calculada pelos atendimentos (AGENDASOLICITACAO).",
                    """
                    SELECT SC.SCNCODG AS CODIGO,
                           SC.SCCDESC AS SOLICITACAO,
                           E.ENCDESC AS STARTUP,
                           P.PJCDESC AS PROJETO,
                           SC.SCDDATA AS DATA,
                           COUNT(A.ASNCODG) AS ATENDIMENTOS,
                           MAX(A.ASDDATA) AS ULTIMO_ATENDIMENTO,
                           CASE WHEN COUNT(A.ASNCODG) > 0 THEN 'Atendida' ELSE 'Pendente' END AS SITUACAO
                      FROM SOLICITACAO SC
                      JOIN PROJETO P ON P.PJNCGEN = SC.SCNCGEN AND P.PJNCODG = SC.SCNCGPJ
                      JOIN ENTIDADE E ON E.ENNCODG = P.PJNCGEN
                      LEFT JOIN AGENDASOLICITACAO A ON A.ASNCGSC = SC.SCNCODG
                     GROUP BY SC.SCNCODG, SC.SCCDESC, E.ENCDESC, P.PJCDESC, SC.SCDDATA
                     ORDER BY SC.SCDDATA DESC, SC.SCNCODG
                    """,
                    List.of(
                            of("Cód.", "CODIGO", 0.6f, ReportFormat.NUMBER),
                            text("Solicitação", "SOLICITACAO", 2.6f),
                            text("Startup", "STARTUP", 2),
                            text("Projeto", "PROJETO", 2.2f),
                            of("Data", "DATA", 1.4f, ReportFormat.DATE_TIME),
                            of("Atendimentos", "ATENDIMENTOS", 1.1f, ReportFormat.NUMBER),
                            of("Último atendimento", "ULTIMO_ATENDIMENTO", 1.5f, ReportFormat.DATE_TIME),
                            text("Situação", "SITUACAO", 1)),
                    null,
                    true),

            new ReportDefinition(
                    "atendimentos",
                    "Atendimentos por analista",
                    "Atendimentos registrados por cada analista/consultor, com a agenda e a solução utilizadas.",
                    """
                    SELECT AN.ENCDESC AS ANALISTA,
                           A.ASDDATA AS DATA,
                           SC.SCCDESC AS SOLICITACAO,
                           E.ENCDESC AS STARTUP,
                           AG.AGCDESC AS AGENDA,
                           SL.SLCDESC AS SOLUCAO,
                           A.ASMOBS AS RESULTADO
                      FROM AGENDASOLICITACAO A
                      JOIN ENTIDADE AN ON AN.ENNCODG = A.ASNCGEN
                      JOIN SOLICITACAO SC ON SC.SCNCODG = A.ASNCGSC
                      JOIN ENTIDADE E ON E.ENNCODG = SC.SCNCGEN
                      JOIN AGENDA AG ON AG.AGNCODG = A.ASNCGAG
                      JOIN SOLUCAO SL ON SL.SLNCODG = AG.AGNCGSL
                     ORDER BY AN.ENCDESC, A.ASDDATA DESC
                    """,
                    List.of(
                            of("Data", "DATA", 1.3f, ReportFormat.DATE_TIME),
                            text("Solicitação", "SOLICITACAO", 2.2f),
                            text("Startup", "STARTUP", 1.8f),
                            text("Agenda", "AGENDA", 2.4f),
                            text("Solução", "SOLUCAO", 1.3f),
                            text("Resultado", "RESULTADO", 2.4f)),
                    "ANALISTA",
                    true),

            new ReportDefinition(
                    "entidades",
                    "Entidades e papéis",
                    "Pessoas e organizações cadastradas, com o documento, os papéis ativos e a quantidade de endereços e e-mails.",
                    """
                    SELECT EN.ENNCODG AS CODIGO,
                           EN.ENCDESC AS NOME,
                           CASE EN.ENCTIPO WHEN 'F' THEN 'Física' ELSE 'Jurídica' END AS TIPO,
                           COALESCE(EN.ENCCPF, EN.ENCCNPJ) AS DOCUMENTO,
                           (SELECT STRING_AGG(R.RECDESC, ', ' ORDER BY R.RENCODG)
                              FROM ENTIDADERELACAO ER
                              JOIN RELACAO R ON R.RENCODG = ER.ERNCGRE
                             WHERE ER.ERNCGEN = EN.ENNCODG AND ER.ERDCANC IS NULL) AS PAPEIS,
                           (SELECT COUNT(*) FROM ENDERECO ED WHERE ED.EDNCGEN = EN.ENNCODG) AS ENDERECOS,
                           (SELECT COUNT(*) FROM EMAIL EM WHERE EM.EMNCGEN = EN.ENNCODG) AS EMAILS
                      FROM ENTIDADE EN
                     ORDER BY EN.ENCDESC
                    """,
                    List.of(
                            of("Cód.", "CODIGO", 0.7f, ReportFormat.NUMBER),
                            text("Nome", "NOME", 3),
                            text("Tipo", "TIPO", 1),
                            of("CPF/CNPJ", "DOCUMENTO", 1.8f, ReportFormat.DOCUMENT),
                            text("Papéis ativos", "PAPEIS", 3),
                            of("Endereços", "ENDERECOS", 1, ReportFormat.NUMBER),
                            of("E-mails", "EMAILS", 1, ReportFormat.NUMBER)),
                    null,
                    true));

    public List<ReportDefinition> all() {
        return reports;
    }

    public Optional<ReportDefinition> find(String id) {
        return reports.stream().filter(report -> report.id().equals(id)).findFirst();
    }
}
