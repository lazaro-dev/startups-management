package br.com.startups.backend.modules;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import br.com.startups.backend.common.validation.Documents;
import jakarta.persistence.EntityManager;

/** Entidade, foto e papéis. Tudo é desfeito ao final de cada teste. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(authorities = "PAPEL_99")
class EntidadeTests {

    private static final byte[] PNG = { (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 1, 2, 3 };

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
        jdbc.update("INSERT INTO RELACAO (RENCODG, RECDESC) VALUES "
                + "(1, 'Usuário'), (2, 'Startup'), (3, 'Responsável'), (7, 'Analista')");
    }

    @ParameterizedTest
    @CsvSource({
            "cpf, 529.982.247-25, true", "cpf, 52998224724, false", "cpf, 11111111111, false",
            "cnpj, 11.222.333/0001-81, true", "cnpj, 12.ABC.345/01DE-35, true",
            "cnpj, 12.ABC.345/01DE-36, false", "cnpj, 00000000000000, false" })
    void validaDigitosVerificadores(String tipo, String documento, boolean valido) {
        boolean resultado = tipo.equals("cpf") ? Documents.isValidCpf(documento) : Documents.isValidCnpj(documento);
        org.junit.jupiter.api.Assertions.assertEquals(valido, resultado, documento);
    }

    @Test
    void criaPessoaFisicaIgnorandoCamposDePessoaJuridica() throws Exception {
        String nascimento = LocalDate.now().minusYears(30).toString();

        criar("{'description':' Ana ','type':'f','cpf':'529.982.247-25','sex':'f','birthDate':'" + nascimento
                + "','cnpj':'11.222.333/0001-81','corporateName':'Não deveria ficar'}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.description").value("Ana"))
                .andExpect(jsonPath("$.type").value("F"))
                .andExpect(jsonPath("$.cpf").value("52998224725"))
                .andExpect(jsonPath("$.sex").value("F"))
                .andExpect(jsonPath("$.birthDate").value(nascimento))
                .andExpect(jsonPath("$.age").value(30))
                .andExpect(jsonPath("$.cnpj", nullValue()))
                .andExpect(jsonPath("$.corporateName", nullValue()))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.hasPhoto").value(false));
    }

    @Test
    void criaPessoaJuridicaComCnpjAlfanumericoESegmento() throws Exception {
        jdbc.update("DELETE FROM SEGMENTO WHERE SGNCODG = 88");
        jdbc.update("INSERT INTO SEGMENTO (SGNCODG, SGCDESC) VALUES (88, 'Teste')");

        criar("{'description':'Pet Care','type':'J','cnpj':'12.abc.345/01de-35','cpf':'529.982.247-25',"
                + "'segmentCode':88}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cnpj").value("12ABC34501DE35"))
                .andExpect(jsonPath("$.cpf", nullValue()))
                .andExpect(jsonPath("$.segmentDescription").value("Teste"));

        criar("{'description':'Sem segmento','type':'J','segmentCode':87}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("segmento")));
    }

    @Test
    void recusaDocumentoInvalidoOuRepetido() throws Exception {
        criar("{'description':'X','type':'F','cpf':'111.111.111-11'}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.cpf").value("O CPF informado é inválido."));
        criar("{'description':'X','type':'X','birthDate':'2999-01-01'}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.type").exists())
                .andExpect(jsonPath("$.errors.birthDate").exists());

        criar("{'description':'A','type':'F','cpf':'52998224725'}").andExpect(status().isCreated());
        criar("{'description':'B','type':'F','cpf':'529.982.247-25'}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("CPF")));
        atualizar(1, "{'description':'A alterada','type':'F','cpf':'52998224725'}").andExpect(status().isOk());
    }

    @Test
    void pesquisaPorDocumentoComMascara() throws Exception {
        criar("{'description':'Ana','type':'F','cpf':'52998224725'}");
        criar("{'description':'Ana-Maria','type':'F'}");
        limparSessao();

        pesquisar("search=529.982", 1);
        pesquisar("search=ana-maria", 1);
        pesquisar("search=ana", 2);
    }

    @Test
    void guardaEServeAFoto() throws Exception {
        criar("{'description':'Ana','type':'F'}");
        limparSessao();
        mvc.perform(get("/entidades/1/foto")).andExpect(status().isNotFound());

        enviarFoto(1, PNG).andExpect(status().isNoContent());
        limparSessao();
        mvc.perform(get("/entidades/1/foto"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(header().string("Cache-Control", "no-cache"))
                .andExpect(content().bytes(PNG));
        pesquisar("", 1).andExpect(jsonPath("$.content[0].hasPhoto").value(true));

        enviarFoto(1, "não é imagem".getBytes())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("JPEG, PNG ou WebP")));
        enviarFoto(1, new byte[2 * 1024 * 1024 + 1])
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("2 MB")));
        enviarFoto(99, PNG).andExpect(status().isNotFound());

        mvc.perform(delete("/entidades/1/foto")).andExpect(status().isNoContent());
        limparSessao();
        mvc.perform(get("/entidades/1/foto")).andExpect(status().isNotFound());
    }

    @Test
    void atribuiCancelaEReativaPapeis() throws Exception {
        criar("{'description':'Ana','type':'F'}");

        papel(1, "{'relationCode':7}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.relationDescription").value("Analista"))
                .andExpect(jsonPath("$.active").value(true));
        papel(1, "{'relationCode':1}").andExpect(status().isCreated());
        papel(1, "{'relationCode':7}").andExpect(status().isConflict());
        papel(1, "{'relationCode':50}").andExpect(status().isBadRequest());
        papel(1, "{}").andExpect(jsonPath("$.errors.relationCode").exists());
        limparSessao();
        pesquisar("", 1).andExpect(jsonPath("$.content[0].activeRoles").value("Usuário, Analista"));

        mvc.perform(delete("/entidades/1/relacoes/7")).andExpect(status().isNoContent());
        mvc.perform(delete("/entidades/1/relacoes/7")).andExpect(status().isBadRequest());
        mvc.perform(delete("/entidades/1/relacoes/2")).andExpect(status().isNotFound());
        limparSessao();
        mvc.perform(get("/entidades/1/relacoes"))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].active").value(false))
                .andExpect(jsonPath("$[1].cancelDate").exists());
        pesquisar("", 1).andExpect(jsonPath("$.content[0].activeRoles").value("Usuário"));

        papel(1, "{'relationCode':7}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.cancelDate", nullValue()));
        mvc.perform(get("/entidades/9/relacoes")).andExpect(status().isNotFound());

        mvc.perform(delete("/entidades/1")).andExpect(status().isNoContent());
        limparSessao();
        mvc.perform(get("/entidades/1")).andExpect(status().isNotFound());
        mvc.perform(get("/entidades/1/relacoes")).andExpect(status().isNotFound());
    }

    @Test
    void responsavelSoNoPapelStartupEComPapelResponsavel() throws Exception {
        criar("{'description':'Startup','type':'J'}");
        criar("{'description':'João','type':'F'}");

        papel(1, "{'relationCode':2,'responsibleCode':2}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Responsável ativo")));
        papel(2, "{'relationCode':3}").andExpect(status().isCreated());
        papel(1, "{'relationCode':1,'responsibleCode':2}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("papel Startup")));
        papel(1, "{'relationCode':2,'responsibleCode':2}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.responsibleName").value("João"));

        limparSessao();
        pesquisar("relation=3", 1).andExpect(jsonPath("$.content[0].description").value("João"));
        pesquisar("relation=2", 1).andExpect(jsonPath("$.content[0].description").value("Startup"));
        pesquisar("relation=7", 0);
        mvc.perform(get("/entidades?relation=x")).andExpect(status().isBadRequest());

        // Por último: a falha no banco invalida a transação do teste, que é única.
        mvc.perform(delete("/entidades/2"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("em uso")));
    }

    private void limparSessao() {
        entityManager.flush();
        entityManager.clear();
    }

    private ResultActions pesquisar(String parametros, int total) throws Exception {
        return mvc.perform(get("/entidades?" + parametros))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(total));
    }

    private ResultActions enviarFoto(int codigo, byte[] conteudo) throws Exception {
        return mvc.perform(multipart(HttpMethod.PUT, "/entidades/" + codigo + "/foto")
                .file(new MockMultipartFile("file", "foto.png", "image/png", conteudo)));
    }

    private ResultActions papel(int entidade, String json) throws Exception {
        return mvc.perform(post("/entidades/" + entidade + "/relacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.replace('\'', '"')));
    }

    private ResultActions criar(String json) throws Exception {
        return mvc.perform(post("/entidades")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.replace('\'', '"')));
    }

    private ResultActions atualizar(int codigo, String json) throws Exception {
        return mvc.perform(put("/entidades/" + codigo)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.replace('\'', '"')));
    }
}
