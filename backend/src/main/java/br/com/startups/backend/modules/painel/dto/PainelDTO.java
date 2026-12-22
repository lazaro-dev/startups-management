package br.com.startups.backend.modules.painel.dto;

import java.util.List;

/** Indicadores e gráficos do painel, todos calculados por consultas SQL. */
public record PainelDTO(List<Indicador> indicators, List<Grafico> charts) {

    public record Indicador(String label, long value) {
    }

    /**
     * @param type forma sugerida: {@code bar} (barras horizontais), {@code column} (colunas, para
     *             séries no tempo) ou {@code segmented} (partes de um todo, numa barra única)
     * @param sql  a consulta que gerou os dados, exibida na tela
     */
    public record Grafico(String id, String title, String type, String sql, List<Ponto> data) {
    }

    public record Ponto(String label, long value) {
    }
}
