package tasks.controller;

import tasks.repository.TarefaRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TarefaControllerTest {

    private static final String URL = "/api/tarefas";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private TarefaRepository repository;

    @BeforeEach
    void limpar() {
        repository.deleteAll();
    }

    private String criar(String json) throws Exception {
        MvcResult resultado = mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn();
        return resultado.getResponse().getHeader("Location");
    }

    // ---------- GET ----------

    @Test
    void getListaVaziaRetorna200ComArrayVazio() throws Exception {
        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void getListaRetornaTodasAsTarefasOrdenadasPorId() throws Exception {
        criar("{\"titulo\":\"Primeira\"}");
        criar("{\"titulo\":\"Segunda\"}");

        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].titulo").value("Primeira"))
                .andExpect(jsonPath("$[1].titulo").value("Segunda"));
    }

    @Test
    void getPorIdExistenteRetorna200() throws Exception {
        String location = criar("{\"titulo\":\"Estudar\",\"descricao\":\"Unidade 2\"}");

        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Estudar"))
                .andExpect(jsonPath("$.descricao").value("Unidade 2"))
                .andExpect(jsonPath("$.status").value("PENDENTE"));
    }

    @Test
    void getPorIdInexistenteRetorna404() throws Exception {
        mvc.perform(get(URL + "/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Tarefa nao encontrada"));
    }

    @Test
    void getPorIdNegativoRetorna404() throws Exception {
        mvc.perform(get(URL + "/-1")).andExpect(status().isNotFound());
    }

    @Test
    void getPorIdNaoNumericoOuOverflowRetorna400() throws Exception {
        mvc.perform(get(URL + "/abc")).andExpect(status().isBadRequest());
        mvc.perform(get(URL + "/99999999999999999999")).andExpect(status().isBadRequest());
    }

    // ---------- POST ----------

    @Test
    void postValidoRetorna201ComLocationEStatusPadrao() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Nova tarefa\",\"descricao\":\"detalhes\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/tarefas/")))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andExpect(jsonPath("$.dataCriacao", notNullValue()));
    }

    @Test
    void postSemTituloRetorna400ComCampo() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{\"titulo\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.titulo").value("e obrigatorio"));
    }

    @Test
    void postComTituloLongoRetorna400() throws Exception {
        String titulo = "x".repeat(101);
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{\"titulo\":\"" + titulo + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.titulo", notNullValue()));
    }

    @Test
    void postComStatusInvalidoRetorna400ListandoValoresAceitos() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"x\",\"status\":\"FEITO\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("CONCLUIDA")));
    }

    @Test
    void postComCampoNaoPermitidoRetorna400() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":50,\"titulo\":\"x\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postComJsonMalformadoRetorna400SemVazarDetalhesInternos() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{titulo:"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("tasks."))))
                .andExpect(content().string(not(containsString("jackson"))));
    }

    @Test
    void postSemJsonRetorna415() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.TEXT_PLAIN).content("titulo"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.title").value("Tipo de conteudo nao suportado"));
    }

    // ---------- PUT ----------

    @Test
    void putValidoSubstituiTarefaEAtualizaData() throws Exception {
        String location = criar("{\"titulo\":\"Antigo\",\"descricao\":\"apagar\"}");
        String antes = JsonPath.read(
                mvc.perform(get(location)).andReturn().getResponse().getContentAsString(), "$.dataAtualizacao");
        Thread.sleep(5);

        mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Novo\",\"status\":\"CONCLUIDA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Novo"))
                .andExpect(jsonPath("$.status").value("CONCLUIDA"))
                .andExpect(jsonPath("$.descricao").doesNotExist())
                .andExpect(jsonPath("$.dataAtualizacao", not(antes)));

        mvc.perform(get(location))
                .andExpect(jsonPath("$.titulo").value("Novo"))
                .andExpect(jsonPath("$.descricao").doesNotExist());
    }

    @Test
    void putSemStatusRetorna400() throws Exception {
        String location = criar("{\"titulo\":\"x\"}");
        mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON).content("{\"titulo\":\"y\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.status").value("e obrigatorio"));
    }

    @Test
    void putEmIdInexistenteRetorna404() throws Exception {
        mvc.perform(put(URL + "/9999").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"y\",\"status\":\"PENDENTE\"}"))
                .andExpect(status().isNotFound());
    }

    // ---------- DELETE ----------

    @Test
    void deleteExistenteRetorna204EDepois404() throws Exception {
        String location = criar("{\"titulo\":\"Excluir\"}");

        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(get(location)).andExpect(status().isNotFound());
        mvc.perform(delete(location)).andExpect(status().isNotFound());
    }

    @Test
    void deleteEmIdInexistenteRetorna404() throws Exception {
        mvc.perform(delete(URL + "/9999")).andExpect(status().isNotFound());
    }

    // ---------- Outros ----------

    @Test
    void metodoNaoSuportadoRetorna405() throws Exception {
        mvc.perform(patch(URL + "/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.title").value("Metodo nao permitido"));
    }

    @Test
    void telaBasicaServidaNaRaiz() throws Exception {
        mvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("form-tarefa")));
        mvc.perform(get("/app.js")).andExpect(status().isOk());
    }

    @Test
    void documentacaoDisponivelEmDocs() throws Exception {
        mvc.perform(get("/docs/openapi.json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/tarefas']", notNullValue()))
                .andExpect(jsonPath("$.paths['/api/tarefas/{id}']", notNullValue()));
    }
}
