package br.com.startups.backend.modules;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

/** Cidade, Bairro e Logradouro. Tudo é desfeito ao final de cada teste. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(authorities = "PAPEL_99")
class LocalizacaoTests {

    private static final String RUA = "{'cep':'56300-000','typeCode':1,'description':'Joaquim Nabuco',"
            + "'uf':'PE','cityCode':1,'districtCode':1}";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void prepararDados() throws Exception {
        TestTables.limparAcompanhamento(jdbc);
        for (String tabela : new String[] { "LOGRADOURO", "BAIRRO", "CIDADE", "ESTADO", "TIPOLOGRADOURO" }) {
            jdbc.update("DELETE FROM " + tabela);
        }

        jdbc.update("INSERT INTO ESTADO (ESCUF, ESCDESC) VALUES ('PE', 'Pernambuco'), ('BA', 'Bahia')");
        jdbc.update("INSERT INTO TIPOLOGRADOURO (TLNCODG, TLCDESC) VALUES (1, 'Rua')");
        criar("cidades", "{'uf':'pe','description':' Petrolina '}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("PE-1"))
                .andExpect(jsonPath("$.description").value("Petrolina"))
                .andExpect(jsonPath("$.districtCount").value(0));
        criar("bairros", "{'uf':'PE','cityCode':1,'description':'Centro'}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("PE-1-1"))
                .andExpect(jsonPath("$.cityDescription").value("Petrolina"));
        limparSessao();
    }

    @Test
    void codigoEhSequencialDentroDoPai() throws Exception {
        criar("cidades", "{'uf':'PE','description':'Recife'}").andExpect(jsonPath("$.id").value("PE-2"));
        criar("cidades", "{'uf':'BA','description':'Juazeiro'}").andExpect(jsonPath("$.id").value("BA-1"));
        criar("bairros", "{'uf':'PE','cityCode':1,'description':'Areia Branca'}")
                .andExpect(jsonPath("$.id").value("PE-1-2"));
        criar("bairros", "{'uf':'BA','cityCode':1,'description':'Centro'}")
                .andExpect(jsonPath("$.id").value("BA-1-1"));
    }

    @Test
    void recusaPaiInexistenteECodigoQueNaoCabe() throws Exception {
        criar("cidades", "{'uf':'ZZ','description':'Nada'}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("estado")));
        criar("bairros", "{'uf':'PE','cityCode':77,'description':'Nada'}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("cidade")));
        criar("bairros", "{'uf':'PE','description':'Nada'}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.cityCode").exists());

        jdbc.update("INSERT INTO CIDADE (CDCUF, CDNCODG, CDCDESC) VALUES ('BA', 9999, 'Última')");
        criar("cidades", "{'uf':'BA','description':'Não cabe'}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("código máximo")));
    }

    @Test
    void consultaAtualizaEExcluiPelaChaveComposta() throws Exception {
        mvc.perform(get("/cidades/pe-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.districtCount").value(1));
        mvc.perform(get("/cidades/PE-9")).andExpect(status().isNotFound());
        mvc.perform(get("/cidades/PE")).andExpect(status().isBadRequest());
        mvc.perform(get("/bairros/PE-1")).andExpect(status().isBadRequest());

        atualizar("bairros/PE-1-1", "{'uf':'pe','cityCode':1,'description':'Centro Novo'}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Centro Novo"));
        atualizar("cidades/PE-1", "{'uf':'BA','description':'Petrolina'}")
                .andExpect(status().isBadRequest());

        mvc.perform(delete("/bairros/PE-1-1")).andExpect(status().isNoContent());
        mvc.perform(delete("/cidades/PE-1")).andExpect(status().isNoContent());
        mvc.perform(get("/cidades/PE-1")).andExpect(status().isNotFound());
    }

    @Test
    void naoExcluiEstadoComCidades() throws Exception {
        mvc.perform(delete("/estados/PE"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("em uso")));
    }

    @Test
    void naoExcluiCidadeComBairros() throws Exception {
        mvc.perform(delete("/cidades/PE-1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("PE-1")));
    }

    @Test
    void naoExcluiBairroComLogradouros() throws Exception {
        criar("logradouros", RUA).andExpect(status().isCreated());
        limparSessao();
        mvc.perform(delete("/bairros/PE-1-1")).andExpect(status().isConflict());
    }

    @Test
    void filtraPeloPaiEPesquisaSoNosCamposProprios() throws Exception {
        criar("cidades", "{'uf':'PE','description':'Recife'}");
        criar("cidades", "{'uf':'BA','description':'Juazeiro'}");
        criar("bairros", "{'uf':'BA','cityCode':1,'description':'Cajueiro'}");

        pesquisar("cidades", "uf=PE", 2);
        pesquisar("cidades", "search=pe", 2);
        pesquisar("cidades", "uf=PE&search=pe", 1);
        pesquisar("bairros", "uf=PE&cityCode=1", 1);
        pesquisar("bairros", "search=petrolina", 1);
        pesquisar("bairros", "uf=PE&cityCode=1&search=petrolina", 0);
        mvc.perform(get("/bairros?cityCode=abc")).andExpect(status().isBadRequest());
    }

    @Test
    void fazCrudDeLogradouro() throws Exception {
        criar("logradouros", RUA)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cep").value("56300000"))
                .andExpect(jsonPath("$.typeDescription").value("Rua"))
                .andExpect(jsonPath("$.cityDescription").value("Petrolina"))
                .andExpect(jsonPath("$.districtDescription").value("Centro"));
        criar("logradouros", RUA).andExpect(status().isConflict());
        criar("logradouros", RUA.replace("56300-000", "5630")).andExpect(jsonPath("$.errors.cep").exists());
        criar("logradouros", RUA.replace("56300-000", "56300001").replace("'districtCode':1", "'districtCode':9"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("bairro")));

        limparSessao();
        pesquisar("logradouros", "search=56300-0", 1);
        pesquisar("logradouros", "search=petrolina", 1);
        pesquisar("logradouros", "uf=PE&cityCode=1&districtCode=1", 1);

        criar("bairros", "{'uf':'PE','cityCode':1,'description':'Areia Branca'}");
        atualizar("logradouros/56300000", RUA.replace("'districtCode':1", "'districtCode':2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.districtDescription").value("Areia Branca"));

        limparSessao();
        mvc.perform(delete("/logradouros/56300000")).andExpect(status().isNoContent());
        pesquisar("logradouros", "", 0);
    }

    /** Grava o que está pendente e esquece as entidades, para que o teste leia o que está no banco. */
    private void limparSessao() {
        entityManager.flush();
        entityManager.clear();
    }

    private void pesquisar(String recurso, String parametros, int total) throws Exception {
        mvc.perform(get("/" + recurso + "?" + parametros))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(total));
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
