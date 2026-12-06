package br.com.lemais.api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração: sobem a aplicação inteira com o banco H2 em memória
 * (perfil "h2"), aplicam as migrations do Flyway e chamam a API via HTTP simulado.
 *
 * Os dados iniciais (V2__dados_iniciais.sql) trazem os cenários de pendência:
 * Carlos com livro atrasado, Beatriz inativa e Daniel com multa pendente.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class BibliotecaApiTest {

    // Gera ISBNs e e-mails únicos, já que o banco é compartilhado entre os testes.
    private static final AtomicLong SEQUENCIA = new AtomicLong(System.currentTimeMillis() % 1_000_000);

    @Autowired
    private MockMvc mockMvc;

    @Test
    void fluxoDeEmprestimoRenovacaoEDevolucao() throws Exception {
        long livroId = cadastrarLivro("DIDATICO");
        long usuarioId = cadastrarUsuario();

        long emprestimoId = id(emprestar(livroId, usuarioId)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("EM_ABERTO"))
                .andExpect(jsonPath("$.situacao").value("EM_DIA"))
                .andExpect(jsonPath("$.usuarioId").value(usuarioId)));

        mockMvc.perform(get("/livros/{id}", livroId))
                .andExpect(jsonPath("$.status").value("EMPRESTADO"));

        emprestar(livroId, usuarioId)
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.mensagem", containsString("não está disponível")));

        mockMvc.perform(patch("/emprestimos/{id}/renovar", emprestimoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.renovacoes").value(1));

        mockMvc.perform(patch("/emprestimos/{id}/renovar", emprestimoId))
                .andExpect(status().is(422));

        mockMvc.perform(patch("/usuarios/{id}/inativar", usuarioId))
                .andExpect(status().is(422));

        mockMvc.perform(patch("/emprestimos/{id}/devolver", emprestimoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONCLUIDO"))
                .andExpect(jsonPath("$.multa").value(0));

        mockMvc.perform(patch("/emprestimos/{id}/devolver", emprestimoId))
                .andExpect(status().is(422));

        mockMvc.perform(get("/livros/{id}", livroId))
                .andExpect(jsonPath("$.status").value("DISPONIVEL"));

        mockMvc.perform(delete("/livros/{id}", livroId))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.mensagem", containsString("INATIVO")));
    }

    @Test
    void naoDeveEmprestarParaUsuarioInativoOuComLivroAtrasado() throws Exception {
        long livroId = cadastrarLivro("COMUM");

        emprestar(livroId, idDoUsuario("beatriz@email.com"))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.mensagem", containsString("inativo")));

        long carlos = idDoUsuario("carlos@email.com");
        emprestar(livroId, carlos)
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.mensagem", containsString("atraso")));

        // "Os Lusíadas" (RARO, R$ 3,00/dia) com 7 dias de atraso.
        mockMvc.perform(get("/usuarios/{id}/situacao", carlos))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.podeEmprestar").value(false))
                .andExpect(jsonPath("$.emprestimosEmAberto[0].situacao").value("EM_ATRASO"))
                .andExpect(jsonPath("$.emprestimosEmAberto[0].diasAtraso").value(7))
                .andExpect(jsonPath("$.multaPrevista").value(21.0));
    }

    @Test
    void usuarioComMultaPendenteSoVoltaAEmprestarDepoisDePagar() throws Exception {
        long daniel = idDoUsuario("daniel@email.com");
        long livroId = cadastrarLivro("COMUM");

        emprestar(livroId, daniel)
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.mensagem", containsString("multa pendente")));

        String multas = mockMvc.perform(get("/multas").param("usuarioId", String.valueOf(daniel)).param("status", "PENDENTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].valor").value(2.0))
                .andReturn().getResponse().getContentAsString();
        long multaId = ((Number) JsonPath.read(multas, "$[0].id")).longValue();

        mockMvc.perform(patch("/multas/{id}/pagar", multaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAGA"));

        mockMvc.perform(patch("/multas/{id}/pagar", multaId))
                .andExpect(status().is(422));

        emprestar(livroId, daniel).andExpect(status().isCreated());

        // O histórico continua mostrando a multa gerada na devolução atrasada.
        mockMvc.perform(get("/emprestimos").param("status", "CONCLUIDO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].status", everyItem(is("CONCLUIDO"))))
                .andExpect(jsonPath("$[?(@.usuarioId == " + daniel + ")].multa", hasItem(2.0)));
    }

    @Test
    void cadastroEBuscaDeLivros() throws Exception {
        long livroId = cadastrarLivro("RARO");

        mockMvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON).content("""
                        {"titulo": "Outro", "autor": "Autor", "isbn": "9788535902771", "categoria": "COMUM"}
                        """))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON).content("""
                        {"titulo": "", "autor": "Autor", "isbn": "978-85", "categoria": "COMUM"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", containsString("O título é obrigatório")))
                .andExpect(jsonPath("$.mensagem", containsString("10 ou 13 dígitos")));

        mockMvc.perform(get("/livros").param("titulo", "CASMURRO").param("categoria", "COMUM"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].titulo", everyItem(containsString("Casmurro"))));

        mockMvc.perform(get("/livros").param("categoria", "FICCAO"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/livros/{id}", livroId).contentType(MediaType.APPLICATION_JSON).content("""
                        {"titulo": "Título", "autor": "Autor", "categoria": "RARO", "status": "EMPRESTADO"}
                        """))
                .andExpect(status().is(422));

        mockMvc.perform(delete("/livros/{id}", livroId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/livros/{id}", livroId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Livro não encontrado"));
    }

    @Test
    void cadastroDeUsuarios() throws Exception {
        mockMvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome": "Outra Ana", "email": "ANA@Email.com"}
                        """))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome": "Sem e-mail", "email": "isto-nao-e-email"}
                        """))
                .andExpect(status().isBadRequest());

        long usuarioId = cadastrarUsuario();

        mockMvc.perform(patch("/usuarios/{id}/inativar", usuarioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));

        mockMvc.perform(patch("/usuarios/{id}/ativar", usuarioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(true));

        mockMvc.perform(get("/usuarios/{id}", 999_999))
                .andExpect(status().isNotFound());
    }

    private ResultActions emprestar(long livroId, long usuarioId) throws Exception {
        return mockMvc.perform(post("/emprestimos").contentType(MediaType.APPLICATION_JSON).content("""
                {"livroId": %d, "usuarioId": %d}
                """.formatted(livroId, usuarioId)));
    }

    private long cadastrarLivro(String categoria) throws Exception {
        String isbn = String.valueOf(9_780_000_000_000L + SEQUENCIA.incrementAndGet());
        return id(mockMvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON).content("""
                        {"titulo": "Livro de teste %s", "autor": "Autora", "isbn": "%s", "categoria": "%s"}
                        """.formatted(isbn, isbn, categoria)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DISPONIVEL")));
    }

    private long cadastrarUsuario() throws Exception {
        long numero = SEQUENCIA.incrementAndGet();
        return id(mockMvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome": "Pessoa %d", "email": "pessoa%d@email.com"}
                        """.formatted(numero, numero)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ativo").value(true)));
    }

    private long idDoUsuario(String email) throws Exception {
        String usuarios = mockMvc.perform(get("/usuarios")).andReturn().getResponse().getContentAsString();
        List<Number> ids = JsonPath.read(usuarios, "$[?(@.email == '" + email + "')].id");
        return ids.get(0).longValue();
    }

    private static long id(ResultActions resultado) throws Exception {
        String json = resultado.andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }
}
