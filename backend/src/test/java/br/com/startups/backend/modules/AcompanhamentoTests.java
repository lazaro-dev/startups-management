package br.com.startups.backend.modules;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

/** Endereços, contatos, e-mails, projetos, histórico, agendas, solicitações, atendimentos, relatórios e painel. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(authorities = "PAPEL_99")
class AcompanhamentoTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void prepararDados() {
        TestTables.limparAcompanhamento(jdbc);
        jdbc.update("DELETE FROM ENTIDADERELACAO");
        jdbc.update("DELETE FROM ENTIDADE");
        jdbc.update("DELETE FROM RELACAO");
        jdbc.update("INSERT INTO RELACAO (RENCODG, RECDESC) VALUES (1, 'Usuário'), (2, 'Startup'), (7, 'Analista')");
        jdbc.update("INSERT INTO ENTIDADE (ENNCODG, ENCDESC, ENCTIPO, ENDCADT) VALUES "
                + "(10, 'Pet Care', 'J', LOCALTIMESTAMP), (16, 'Carlos', 'F', LOCALTIMESTAMP), "
                + "(20, 'Sem Papel', 'F', LOCALTIMESTAMP)");
        jdbc.update("INSERT INTO ENTIDADERELACAO (ERNCGRE, ERNCGEN, ERDDATA) VALUES "
                + "(2, 10, LOCALTIMESTAMP), (7, 16, LOCALTIMESTAMP)");

        jdbc.update("DELETE FROM FASE WHERE FSNCODG IN (91, 92)");
        jdbc.update("INSERT INTO FASE (FSNCODG, FSCDESC, FSNORD) VALUES (91, 'Fase A', 1), (92, 'Fase B', 2)");
        jdbc.update("DELETE FROM SOLUCAO WHERE SLNCODG = 91");
        jdbc.update("INSERT INTO SOLUCAO (SLNCODG, SLCDESC) VALUES (91, 'Mentoria Teste')");
    }

    @Test
    void enderecosContatosEEmailsDaEntidade() throws Exception {
        enviar(post("/enderecos"), "{\"entityCode\":10,\"description\":\"Sede\",\"cep\":\"56300-000\",\"number\":\"10\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("10-1"))
                .andExpect(jsonPath("$.fullAddress").value("Rua Joaquim Nabuco, 10 - Centro, Petrolina/PE"));
        enviar(post("/enderecos"), "{\"entityCode\":10,\"description\":\"Filial\",\"cep\":\"56328903\"}")
                .andExpect(jsonPath("$.id").value("10-2"));
        enviar(post("/enderecos"), "{\"entityCode\":10,\"description\":\"X\",\"cep\":\"99999999\"}")
                .andExpect(status().isBadRequest());
        enviar(post("/enderecos"), "{\"entityCode\":999,\"description\":\"X\",\"cep\":\"56300000\"}")
                .andExpect(status().isBadRequest());

        enviar(post("/contatos"),
                "{\"entityCode\":10,\"addressCode\":1,\"description\":\"Celular\",\"number\":\"(87) 99999-0000\",\"type\":\"w\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("10-1-1"))
                .andExpect(jsonPath("$.number").value("87999990000"))
                .andExpect(jsonPath("$.typeLabel").value("WhatsApp"));
        enviar(post("/contatos"),
                "{\"entityCode\":10,\"addressCode\":9,\"description\":\"X\",\"number\":\"8799990000\",\"type\":\"F\"}")
                .andExpect(status().isBadRequest());

        recarregar();
        mvc.perform(get("/enderecos/10-1")).andExpect(jsonPath("$.contactCount").value(1));
        mvc.perform(get("/contatos").param("search", "99999-0000")).andExpect(jsonPath("$.totalItems").value(1));

        enviar(post("/emails"), "{\"entityCode\":10,\"address\":\"Contato@PetCare.com\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("10-01"))
                .andExpect(jsonPath("$.address").value("contato@petcare.com"));
        enviar(post("/emails"), "{\"entityCode\":10,\"address\":\"vendas@petcare.com\"}")
                .andExpect(jsonPath("$.id").value("10-02"));
        enviar(post("/emails"), "{\"entityCode\":10,\"address\":\"CONTATO@petcare.com\"}")
                .andExpect(status().isConflict());
        enviar(post("/emails"), "{\"entityCode\":10,\"address\":\"invalido\"}")
                .andExpect(status().isBadRequest());
        enviar(put("/emails/10-01"), "{\"entityCode\":10,\"address\":\"novo@petcare.com\"}")
                .andExpect(status().isOk());

        // Por último: a violação da chave estrangeira aborta a transação compartilhada do teste.
        recarregar();
        mvc.perform(delete("/enderecos/10-1")).andExpect(status().isConflict());
    }

    @Test
    void projetoSoDeStartupEFaseAtualVemDoHistoricoMaisRecente() throws Exception {
        enviar(post("/projetos"), "{\"startupCode\":20,\"description\":\"App\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("A entidade 20 (Sem Papel) não tem o papel Startup ativo."));
        enviar(post("/projetos"), "{\"startupCode\":10,\"description\":\"App\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("10-1"))
                .andExpect(jsonPath("$.date").exists())
                .andExpect(jsonPath("$.currentPhaseDescription").doesNotExist());

        historico(91, "2026-01-01T10:00", null).andExpect(status().isCreated());
        historico(92, "2026-02-01T10:00", 16).andExpect(status().isCreated())
                .andExpect(jsonPath("$.analystName").value("Carlos"));
        // Lançado depois, mas com data anterior: não muda a fase atual.
        historico(91, "2026-01-15T10:00", null).andExpect(status().isCreated());
        historico(91, null, 20).andExpect(status().isBadRequest());

        recarregar();
        mvc.perform(get("/projetos/10-1"))
                .andExpect(jsonPath("$.currentPhaseCode").value(92))
                .andExpect(jsonPath("$.currentPhaseDescription").value("Fase B"))
                .andExpect(jsonPath("$.historyCount").value(3));
        mvc.perform(get("/projetos").param("phaseCode", "92")).andExpect(jsonPath("$.totalItems").value(1));
        mvc.perform(get("/projetos").param("phaseCode", "91")).andExpect(jsonPath("$.totalItems").value(0));
        mvc.perform(get("/historicos").param("startupCode", "10").param("projectCode", "1"))
                .andExpect(jsonPath("$.totalItems").value(3))
                .andExpect(jsonPath("$.content[0].phaseCode").value(92));

        // O projeto não troca de startup, pois isso mudaria a chave.
        enviar(put("/projetos/10-1"), "{\"startupCode\":15,\"description\":\"App\"}")
                .andExpect(status().isBadRequest());
    }

    @Test
    void solicitacaoFicaAtendidaComUmAtendimento() throws Exception {
        enviar(post("/agendas"),
                "{\"description\":\"Mentoria\",\"solutionCode\":91,\"startDate\":\"2026-02-10\",\"endDate\":\"2026-02-01\"}")
                .andExpect(status().isBadRequest());
        Integer agenda = codigo(enviar(post("/agendas"),
                "{\"description\":\"Mentoria\",\"solutionCode\":91,\"startDate\":\"2020-01-01\",\"endDate\":\"2020-01-31\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("Encerrada")));

        enviar(post("/projetos"), "{\"startupCode\":10,\"description\":\"App\"}").andExpect(status().isCreated());
        Integer solicitacao = codigo(enviar(post("/solicitacoes"),
                "{\"description\":\"Ajuda financeira\",\"startupCode\":10,\"projectCode\":1}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("Pendente")));

        String atendimento = "{\"requestCode\":%d,\"agendaCode\":%d,\"analystCode\":%d,\"result\":\"Ok\"}";
        enviar(post("/atendimentos"), atendimento.formatted(solicitacao, agenda, 20))
                .andExpect(status().isBadRequest());
        enviar(post("/atendimentos"), atendimento.formatted(solicitacao, agenda, 16))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(solicitacao + "-1"))
                .andExpect(jsonPath("$.solutionDescription").value("Mentoria Teste"));

        recarregar();
        mvc.perform(get("/solicitacoes/" + solicitacao)).andExpect(jsonPath("$.status").value("Atendida"));
        mvc.perform(get("/solicitacoes").param("status", "pendente")).andExpect(jsonPath("$.totalItems").value(0));
        mvc.perform(get("/solicitacoes").param("status", "atendida")).andExpect(jsonPath("$.totalItems").value(1));
        mvc.perform(get("/agendas/" + agenda)).andExpect(jsonPath("$.attendanceCount").value(1));
    }

    @Test
    void relatoriosEmPdfEPainelGeradosPorConsultasSql() throws Exception {
        enviar(post("/projetos"), "{\"startupCode\":10,\"description\":\"App\"}");
        historico(92, "2026-02-01T10:00", 16);
        recarregar();

        mvc.perform(get("/relatorios"))
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].sql").value(startsWith("SELECT")));

        for (String relatorio : new String[] { "projetos", "solicitacoes", "atendimentos", "entidades" }) {
            byte[] pdf = mvc.perform(get("/relatorios/" + relatorio + "/pdf"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                    .andReturn().getResponse().getContentAsByteArray();
            assertThat(new String(pdf, 0, 5)).isEqualTo("%PDF-");
        }
        mvc.perform(get("/relatorios/inexistente/pdf")).andExpect(status().isNotFound());

        mvc.perform(get("/painel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.indicators", hasSize(4)))
                .andExpect(jsonPath("$.indicators[0].value").value(1))
                .andExpect(jsonPath("$.indicators[1].value").value(1))
                .andExpect(jsonPath("$.charts", hasSize(4)))
                .andExpect(jsonPath("$.charts[2].data", hasSize(6)));
    }

    private ResultActions historico(int fase, String data, Integer analista) throws Exception {
        return enviar(post("/historicos"), "{\"startupCode\":10,\"projectCode\":1,\"phaseCode\":%d,\"date\":%s,\"analystCode\":%s}"
                .formatted(fase, data == null ? "null" : "\"" + data + "\"", analista));
    }

    private ResultActions enviar(
            org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request, String body)
            throws Exception {
        return mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static Integer codigo(ResultActions result) throws Exception {
        return com.jayway.jsonpath.JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.code");
    }

    /** Grava o pendente e esvazia a sessão, para os campos calculados serem lidos de novo do banco. */
    private void recarregar() {
        entityManager.flush();
        entityManager.clear();
    }
}
