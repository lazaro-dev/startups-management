package br.com.startups.backend.modules;

import static org.assertj.core.api.Assertions.assertThat;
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
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import jakarta.persistence.EntityManager;

/** Login, token e permissões pelos papéis, com requisições reais (sem usuário simulado). */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void prepararDados() {
        TestTables.limparAcompanhamento(jdbc);
        jdbc.update("DELETE FROM ENTIDADERELACAO");
        jdbc.update("DELETE FROM ENTIDADE");
        jdbc.update("DELETE FROM RELACAO");
        jdbc.update("INSERT INTO RELACAO (RENCODG, RECDESC) VALUES "
                + "(1, 'Usuário'), (5, 'Gerente'), (7, 'Analista'), (99, 'Admin. do Sistema')");

        criarUsuario(1, "Administrador", "admin", "admin123", 1, 99);
        criarUsuario(13, "Katia do Sebrae", "katia", "katia123", 1, 5);
        criarUsuario(16, "Carlos Antonio", "carlos", "carlos123", 5);
        criarUsuario(17, "Ana Analista", "ana", "ana12345", 1, 7);
        criarUsuario(18, "Joao Usuario", "joao", "joao1234", 1);
    }

    @Test
    void loginDevolveTokenEPapeisSemDiferenciarMaiusculas() throws Exception {
        String token = login("ADMIN", "admin123")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiresAt").exists())
                .andExpect(jsonPath("$.user.code").value(1))
                .andExpect(jsonPath("$.user.login").value("admin"))
                .andExpect(jsonPath("$.user.roles[0]").value(1))
                .andExpect(jsonPath("$.user.roles[1]").value(99))
                .andReturn().getResponse().getContentAsString();

        mvc.perform(autenticado(get("/auth/me"), JsonPath.read(token, "$.token")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Administrador"));
    }

    @Test
    void credenciaisInvalidasOuSemPapelDeAcesso() throws Exception {
        login("admin", "errada").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Login ou senha inválidos."));
        login("ninguem", "admin123").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Login ou senha inválidos."));
        login("", "").andExpect(status().isBadRequest());

        // Gerente sem o papel Usuário: a senha confere, mas não entra.
        login("carlos", "carlos123").andExpect(status().isForbidden());
    }

    @Test
    void requisicaoSemTokenOuComTokenInvalido() throws Exception {
        mvc.perform(get("/estados")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Faça login para continuar."));
        mvc.perform(autenticado(get("/estados"), "token.invalido.123")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(
                        "Sua sessão expirou ou não é mais válida. Faça login novamente."));

        // Liberados: health e a foto (lida por tags <img>, que não enviam o token).
        mvc.perform(get("/health")).andExpect(status().isOk());
        mvc.perform(get("/entidades/1/foto")).andExpect(status().isNotFound());
    }

    @Test
    void usuarioComumConsultaMasNaoAltera() throws Exception {
        String katia = token("katia", "katia123");

        mvc.perform(autenticado(get("/estados"), katia)).andExpect(status().isOk());
        mvc.perform(autenticado(post("/estados"), katia)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"uf\":\"ZZ\",\"description\":\"Teste\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Você não tem permissão para esta operação."));
        mvc.perform(autenticado(delete("/entidades/16"), katia)).andExpect(status().isForbidden());
    }

    /** Corpo vazio: 400 indica que a segurança deixou passar; 403, que barrou. */
    @Test
    void permissoesPorPapelNoAcompanhamento() throws Exception {
        String gerente = token("katia", "katia123");
        String analista = token("ana", "ana12345");
        String usuario = token("joao", "joao1234");

        for (String recurso : new String[] { "/projetos", "/agendas", "/solicitacoes" }) {
            mvc.perform(autenticado(post(recurso), gerente).contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(status().isBadRequest());
            mvc.perform(autenticado(post(recurso), analista).contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(status().isForbidden());
        }

        for (String recurso : new String[] { "/historicos", "/atendimentos" }) {
            mvc.perform(autenticado(post(recurso), analista).contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(status().isBadRequest());
            mvc.perform(autenticado(post(recurso), usuario).contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(status().isForbidden());
        }

        // Cadastros continuam só com o administrador; leitura, painel e relatórios, com qualquer usuário.
        mvc.perform(autenticado(post("/enderecos"), gerente).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(autenticado(get("/painel"), usuario)).andExpect(status().isOk());
        mvc.perform(autenticado(get("/relatorios"), usuario)).andExpect(status().isOk());
    }

    @Test
    void cancelarOPapelDeAcessoInvalidaOTokenNaHora() throws Exception {
        String katia = token("katia", "katia123");
        mvc.perform(autenticado(get("/estados"), katia)).andExpect(status().isOk());

        jdbc.update("UPDATE ENTIDADERELACAO SET ERDCANC = LOCALTIMESTAMP WHERE ERNCGEN = 13 AND ERNCGRE = 1");

        mvc.perform(autenticado(get("/estados"), katia)).andExpect(status().isUnauthorized());
    }

    @Test
    void adminCadastraEntidadeComLoginESenha() throws Exception {
        String admin = token("admin", "admin123");

        String body = mvc.perform(autenticado(post("/entidades"), admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(entidade("Nova Pessoa", "Nova.Pessoa", "segredo1")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.login").value("nova.pessoa"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        Integer code = JsonPath.read(body, "$.code");
        entityManager.flush();

        assertThat(jdbc.queryForObject("SELECT ENNCADT FROM ENTIDADE WHERE ENNCODG = ?", Integer.class, code))
                .as("quem cadastrou").isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT ENCPSWD FROM ENTIDADE WHERE ENNCODG = ?", String.class, code))
                .startsWith("$2a$");

        // Sem o papel Usuário ainda não entra; depois de recebê-lo, entra.
        login("nova.pessoa", "segredo1").andExpect(status().isForbidden());
        mvc.perform(autenticado(post("/entidades/" + code + "/relacoes"), admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"relationCode\":1}"))
                .andExpect(status().isCreated());
        login("nova.pessoa", "segredo1").andExpect(status().isOk());

        // Editar sem senha mantém a atual.
        mvc.perform(autenticado(put("/entidades/" + code), admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(entidade("Nova Pessoa Editada", "nova.pessoa", "")))
                .andExpect(status().isOk());
        login("nova.pessoa", "segredo1").andExpect(status().isOk());

        // Tirar o login apaga a senha.
        mvc.perform(autenticado(put("/entidades/" + code), admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(entidade("Nova Pessoa Editada", "", "")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").doesNotExist());
        entityManager.flush();
        assertThat(jdbc.queryForObject("SELECT ENCPSWD FROM ENTIDADE WHERE ENNCODG = ?", String.class, code))
                .isNull();
    }

    @Test
    void loginExigeSenhaNaCriacaoENaoSeRepete() throws Exception {
        String admin = token("admin", "admin123");

        mvc.perform(autenticado(post("/entidades"), admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(entidade("Sem Senha", "sem.senha", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Informe a senha para o login."));
        mvc.perform(autenticado(post("/entidades"), admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(entidade("Outra Katia", "KATIA", "segredo1")))
                .andExpect(status().isConflict());
        mvc.perform(autenticado(post("/entidades"), admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(entidade("Curta", "ab", "123")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.login").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void trocaAPropriaSenha() throws Exception {
        String katia = token("katia", "katia123");

        mvc.perform(autenticado(put("/auth/senha"), katia)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"errada\",\"newPassword\":\"nova1234\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("A senha atual não confere."));
        mvc.perform(autenticado(put("/auth/senha"), katia)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"katia123\",\"newPassword\":\"nova1234\"}"))
                .andExpect(status().isNoContent());

        login("katia", "katia123").andExpect(status().isUnauthorized());
        login("katia", "nova1234").andExpect(status().isOk());
    }

    @Test
    void adminNaoTiraOProprioAcesso() throws Exception {
        String admin = token("admin", "admin123");

        mvc.perform(autenticado(delete("/entidades/1/relacoes/99"), admin))
                .andExpect(status().isBadRequest());
        mvc.perform(autenticado(delete("/entidades/1"), admin))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Você não pode excluir a sua própria entidade."));
    }

    private void criarUsuario(int code, String name, String login, String password, int... roles) {
        jdbc.update("INSERT INTO ENTIDADE (ENNCODG, ENCDESC, ENCTIPO, ENDCADT, ENCLOGN, ENCPSWD) "
                + "VALUES (?, ?, 'F', LOCALTIMESTAMP, ?, ?)", code, name, login, passwordEncoder.encode(password));

        for (int role : roles) {
            jdbc.update("INSERT INTO ENTIDADERELACAO (ERNCGRE, ERNCGEN, ERDDATA) VALUES (?, ?, LOCALTIMESTAMP)",
                    role, code);
        }
    }

    private ResultActions login(String login, String password) throws Exception {
        return mvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"%s\",\"password\":\"%s\"}".formatted(login, password)));
    }

    private String token(String login, String password) throws Exception {
        String body = login(login, password).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private static MockHttpServletRequestBuilder autenticado(MockHttpServletRequestBuilder request, String token) {
        return request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }

    private static String entidade(String name, String login, String password) {
        return "{\"description\":\"%s\",\"type\":\"F\",\"login\":\"%s\",\"password\":\"%s\"}"
                .formatted(name, login, password);
    }
}
