package br.com.startups.backend.modules.painel.service;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.startups.backend.modules.painel.dto.PainelDTO;
import br.com.startups.backend.modules.painel.dto.PainelDTO.Grafico;
import br.com.startups.backend.modules.painel.dto.PainelDTO.Indicador;
import br.com.startups.backend.modules.painel.dto.PainelDTO.Ponto;

/**
 * Painel de acompanhamento. Cada gráfico é uma consulta SQL que devolve as colunas ROTULO e VALOR;
 * para incluir um gráfico novo basta declarar outra consulta em {@link #CHARTS}.
 */
@Service
public class PainelService {

    private static final String INDICATORS_SQL = """
            SELECT (SELECT COUNT(*) FROM ENTIDADERELACAO
                     WHERE ERNCGRE = 2 AND ERDCANC IS NULL) AS STARTUPS,
                   (SELECT COUNT(*) FROM PROJETO) AS PROJETOS,
                   (SELECT COUNT(*) FROM SOLICITACAO SC
                     WHERE NOT EXISTS (SELECT 1 FROM AGENDASOLICITACAO A
                                        WHERE A.ASNCGSC = SC.SCNCODG)) AS PENDENTES,
                   (SELECT COUNT(*) FROM AGENDA
                     WHERE (AGDINIC IS NOT NULL OR AGDFINL IS NOT NULL)
                       AND CURRENT_DATE BETWEEN COALESCE(AGDINIC, CURRENT_DATE)
                                            AND COALESCE(AGDFINL, CURRENT_DATE)) AS AGENDAS
            """;

    private record ChartQuery(String id, String title, String type, String sql) {
    }

    private static final List<ChartQuery> CHARTS = List.of(
            new ChartQuery("projetos-por-fase", "Projetos por fase atual", "bar", """
                    SELECT ROTULO, VALOR
                      FROM (SELECT F.FSCDESC AS ROTULO, COUNT(V.PJNCODG) AS VALOR, F.FSNORD AS ORDEM
                              FROM FASE F
                              LEFT JOIN VW_PROJETO_FASE_ATUAL V ON V.FSNCODG = F.FSNCODG
                             GROUP BY F.FSNCODG, F.FSCDESC, F.FSNORD
                            UNION ALL
                            SELECT 'Sem avaliação', COUNT(*), 999
                              FROM PROJETO P
                             WHERE NOT EXISTS (SELECT 1 FROM HISTORICO H
                                                WHERE H.HTNCGEN = P.PJNCGEN AND H.HTNCGPJ = P.PJNCODG)) X
                     ORDER BY ORDEM
                    """),
            new ChartQuery("startups-por-segmento", "Startups por segmento", "segmented", """
                    SELECT COALESCE(S.SGCDESC, 'Sem segmento') AS ROTULO, COUNT(*) AS VALOR
                      FROM ENTIDADERELACAO ER
                      JOIN ENTIDADE E ON E.ENNCODG = ER.ERNCGEN
                      LEFT JOIN SEGMENTO S ON S.SGNCODG = E.ENNCGSG
                     WHERE ER.ERNCGRE = 2 AND ER.ERDCANC IS NULL
                     GROUP BY S.SGCDESC
                     ORDER BY VALOR DESC, ROTULO
                    """),
            new ChartQuery("solicitacoes-por-mes", "Solicitações nos últimos 6 meses", "column", """
                    SELECT TO_CHAR(M.MES, 'MM/YYYY') AS ROTULO, COUNT(SC.SCNCODG) AS VALOR
                      FROM GENERATE_SERIES(DATE_TRUNC('month', LOCALTIMESTAMP) - INTERVAL '5 months',
                                           DATE_TRUNC('month', LOCALTIMESTAMP),
                                           INTERVAL '1 month') AS M (MES)
                      LEFT JOIN SOLICITACAO SC ON DATE_TRUNC('month', SC.SCDDATA) = M.MES
                     GROUP BY M.MES
                     ORDER BY M.MES
                    """),
            new ChartQuery("atendimentos-por-solucao", "Atendimentos por solução", "bar", """
                    SELECT SL.SLCDESC AS ROTULO, COUNT(*) AS VALOR
                      FROM AGENDASOLICITACAO A
                      JOIN AGENDA AG ON AG.AGNCODG = A.ASNCGAG
                      JOIN SOLUCAO SL ON SL.SLNCODG = AG.AGNCGSL
                     GROUP BY SL.SLCDESC
                     ORDER BY VALOR DESC, ROTULO
                    """));

    private final JdbcTemplate jdbc;

    public PainelService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public PainelDTO load() {
        Map<String, Object> totals = jdbc.queryForMap(INDICATORS_SQL);

        List<Indicador> indicators = List.of(
                new Indicador("Startups ativas", number(totals.get("STARTUPS"))),
                new Indicador("Projetos", number(totals.get("PROJETOS"))),
                new Indicador("Solicitações pendentes", number(totals.get("PENDENTES"))),
                new Indicador("Agendas em andamento", number(totals.get("AGENDAS"))));

        List<Grafico> charts = CHARTS.stream()
                .map(chart -> new Grafico(chart.id(), chart.title(), chart.type(), chart.sql().strip(),
                        jdbc.query(chart.sql(), (rs, row) -> new Ponto(rs.getString("ROTULO"), rs.getLong("VALOR")))))
                .toList();

        return new PainelDTO(indicators, charts);
    }

    private static long number(Object value) {
        return value == null ? 0 : ((Number) value).longValue();
    }
}
