package br.com.startups.backend.modules.estado;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/**
 * Valida a base genérica de CRUD por meio do cadastro de Estado. Usa UFs fictícias e desfaz tudo ao
 * final de cada teste, então pode rodar no banco de desenvolvimento.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(authorities = "PAPEL_99")
class EstadoCrudTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void criaNormalizandoUfEDescricao() throws Exception {
        criar("zz", "  Teste Um ")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uf").value("ZZ"))
                .andExpect(jsonPath("$.description").value("Teste Um"));

        mvc.perform(get("/estados/zz")).andExpect(status().isOk());
    }

    @Test
    void retorna409ParaUfDuplicada() throws Exception {
        criar("ZZ", "Teste");
        criar("zz", "Outro")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("ZZ")));
    }

    @Test
    void retorna400ComErrosPorCampo() throws Exception {
        criar("Z1", "")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.uf").exists())
                .andExpect(jsonPath("$.errors.description").exists());
    }

    @Test
    void retorna400ParaJsonInvalidoEParametroInvalido() throws Exception {
        mvc.perform(post("/estados").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").doesNotExist());
        mvc.perform(get("/estados?page=abc")).andExpect(status().isBadRequest());
    }

    @Test
    void retorna404E405() throws Exception {
        mvc.perform(get("/estados/ZZ")).andExpect(status().isNotFound());
        mvc.perform(delete("/estados/ZZ")).andExpect(status().isNotFound());
        mvc.perform(get("/nao-existe")).andExpect(status().isNotFound());
        mvc.perform(patch("/estados")).andExpect(status().isMethodNotAllowed());
    }

    @Test
    void atualizaERejeitaUfDivergente() throws Exception {
        criar("ZZ", "Teste");

        atualizar("zz", "ZZ", "Alterado")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Alterado"));
        atualizar("ZZ", "ZY", "Alterado").andExpect(status().isBadRequest());
    }

    @Test
    void exclui() throws Exception {
        criar("ZZ", "Teste");
        mvc.perform(delete("/estados/zz")).andExpect(status().isNoContent());
        mvc.perform(get("/estados/ZZ")).andExpect(status().isNotFound());
    }

    @Test
    void pesquisaPaginandoEOrdenando() throws Exception {
        criar("ZZ", "Xpto Um");
        criar("ZX", "Xpto Dois");
        criar("ZY", "Xpto Tres");

        mvc.perform(get("/estados").param("search", "XPTO").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].uf").value("ZX"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.totalItems").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));

        mvc.perform(get("/estados").param("search", "xpto").param("size", "2").param("page", "2"))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].uf").value("ZZ"));
    }

    @Test
    void pesquisaNaoTrataCaracteresDigitadosComoCuringa() throws Exception {
        criar("ZZ", "Xpto 100%");
        criar("ZY", "Xpto 1000");

        mvc.perform(get("/estados").param("search", "xpto 100%"))
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.content[0].uf").value("ZZ"));
    }

    private ResultActions criar(String uf, String description) throws Exception {
        return mvc.perform(post("/estados")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(uf, description)));
    }

    private ResultActions atualizar(String id, String uf, String description) throws Exception {
        return mvc.perform(put("/estados/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(uf, description)));
    }

    private String json(String uf, String description) {
        return "{\"uf\":\"%s\",\"description\":\"%s\"}".formatted(uf, description);
    }
}
