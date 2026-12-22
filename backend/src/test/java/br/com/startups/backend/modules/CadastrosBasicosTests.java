package br.com.startups.backend.modules;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** As tabelas são esvaziadas dentro da transação de cada teste, que é desfeita ao final. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(authorities = "PAPEL_99")
class CadastrosBasicosTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void esvaziarTabelas() {
        TestTables.limparAcompanhamento(jdbc);
        for (String tabela : new String[] { "ENTIDADERELACAO", "LOGRADOURO", "TIPOLOGRADOURO", "RELACAO", "SEGMENTO", "FASE", "SOLUCAO" }) {
            jdbc.update("DELETE FROM " + tabela);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = { "tipos-logradouro", "segmentos", "solucoes" })
    void fazCrudComCodigoSequencial(String recurso) throws Exception {
        criar(recurso, "{'description':' Primeiro '}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.description").value("Primeiro"));
        criar(recurso, "{'description':'Segundo'}").andExpect(jsonPath("$.code").value(2));

        atualizar(recurso + "/2", "{'description':'Alterado'}").andExpect(status().isOk());
        mvc.perform(get("/" + recurso).param("search", "ALTER"))
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.content[0].code").value(2));
        mvc.perform(get("/" + recurso).param("search", "1"))
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.content[0].code").value(1));

        mvc.perform(delete("/" + recurso + "/1")).andExpect(status().isNoContent());
        mvc.perform(get("/" + recurso + "/1")).andExpect(status().isNotFound());
        mvc.perform(get("/" + recurso + "/abc")).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @CsvSource({ "tipos-logradouro,40", "segmentos,30", "solucoes,30" })
    void respeitaTamanhoDaDescricao(String recurso, int tamanho) throws Exception {
        criar(recurso, "{'description':'" + "x".repeat(tamanho) + "'}").andExpect(status().isCreated());
        criar(recurso, "{'description':'" + "x".repeat(tamanho + 1) + "'}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.description").exists());
    }

    @Test
    void recusaQuandoOCodigoNaoCabeMaisNaColuna() throws Exception {
        jdbc.update("INSERT INTO SEGMENTO (SGNCODG, SGCDESC) VALUES (99, 'Último')");

        criar("segmentos", "{'description':'Não cabe'}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("código máximo")));
    }

    @Test
    void relacaoUsaOCodigoInformado() throws Exception {
        criar("relacoes", "{'code':99,'description':'Admin'}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(99));
        criar("relacoes", "{'code':99,'description':'Outro'}").andExpect(status().isConflict());
        criar("relacoes", "{'description':'Sem código'}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.code").exists());
        criar("relacoes", "{'code':100,'description':'Grande'}").andExpect(status().isBadRequest());
        atualizar("relacoes/99", "{'code':98,'description':'Admin'}").andExpect(status().isBadRequest());
    }

    @Test
    void faseGuardaOrdemECriteriosEListaPelaOrdem() throws Exception {
        criar("fases", "{'description':'Depois','position':2,'criteria':' '}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.criteria", nullValue()));
        String criterios = "c".repeat(5000);
        criar("fases", "{'description':'Antes','position':1,'criteria':'" + criterios + "'}")
                .andExpect(jsonPath("$.criteria").value(criterios));

        mvc.perform(get("/fases"))
                .andExpect(jsonPath("$.content[0].description").value("Antes"))
                .andExpect(jsonPath("$.content[1].description").value("Depois"));

        criar("fases", "{'description':'Sem ordem'}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.position").exists());
    }

    private ResultActions criar(String recurso, String json) throws Exception {
        return mvc.perform(post("/" + recurso)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.replace('\'', '"')));
    }

    private ResultActions atualizar(String caminho, String json) throws Exception {
        return mvc.perform(put("/" + caminho)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.replace('\'', '"')));
    }
}
