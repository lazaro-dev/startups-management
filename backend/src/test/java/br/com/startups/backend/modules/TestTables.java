package br.com.startups.backend.modules;

import org.springframework.jdbc.core.JdbcTemplate;

/** Limpeza das tabelas nos testes (dentro da transação do teste, então nada é gravado de fato). */
final class TestTables {

    /** Tabelas que referenciam entidades, endereços, fases e soluções, na ordem das chaves estrangeiras. */
    private static final String[] ACOMPANHAMENTO = {
            "AGENDASOLICITACAO", "SOLICITACAO", "AGENDA", "HISTORICO", "PROJETO", "EMAIL", "CONTATO", "ENDERECO" };

    private TestTables() {
    }

    static void limparAcompanhamento(JdbcTemplate jdbc) {
        for (String tabela : ACOMPANHAMENTO) {
            jdbc.update("DELETE FROM " + tabela);
        }
    }
}
