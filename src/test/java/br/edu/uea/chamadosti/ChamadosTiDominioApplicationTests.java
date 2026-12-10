package br.edu.uea.chamadosti;

import br.edu.uea.chamadosti.repository.CategoriaRepository;
import br.edu.uea.chamadosti.repository.ChamadoRepository;
import br.edu.uea.chamadosti.repository.EquipeRepository;
import br.edu.uea.chamadosti.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ChamadosTiDominioApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EquipeRepository equipeRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ChamadoRepository chamadoRepository;

    @Test
    void deveGerarEsquemaH2ECarregarEntidadesIniciais() {
        assertThat(equipeRepository.count()).isGreaterThanOrEqualTo(3);
        assertThat(categoriaRepository.count()).isGreaterThanOrEqualTo(4);
        assertThat(usuarioRepository.count()).isGreaterThanOrEqualTo(4);
        assertThat(chamadoRepository.count()).isGreaterThanOrEqualTo(2);
    }

    @Test
    void deveCriarUsuarioEAbrirChamadoViaApiRestful() throws Exception {
        String novoUsuarioJson = """
                {
                  "nome": "Lucas Logística",
                  "matricula": "SOL100",
                  "email": "lucas.logistica@uea.edu.br",
                  "setor": "Logística",
                  "contato": "92991112233",
                  "perfil": "SOLICITANTE"
                }
                """;

        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(novoUsuarioJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.matricula").value("SOL100"))
                .andExpect(jsonPath("$.setor").value("Logística"));

        Long solicitanteId = usuarioRepository.findByMatriculaIgnoreCase("SOL100").orElseThrow().getId();

        String novoChamadoJson = """
                {
                  "titulo": "Impressora sem comunicação na rede",
                  "descricao": "A multifuncional do setor não responde aos comandos de impressão.",
                  "equipamento": "IMP-LOG-01",
                  "setor": "Logística",
                  "prioridade": "ALTA",
                  "solicitante": { "id": %d },
                  "categoria": { "id": 2 }
                }
                """.formatted(solicitanteId);

        mockMvc.perform(post("/api/chamados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(novoChamadoJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.protocolo").isNotEmpty())
                .andExpect(jsonPath("$.status").value("ABERTO"))
                .andExpect(jsonPath("$.solicitante.matricula").value("SOL100"))
                .andExpect(jsonPath("$.categoria.nome").value("Impressoras"))
                .andExpect(jsonPath("$.equipe.nome").value("Suporte Nível 1"));

        mockMvc.perform(get("/api/chamados").param("setor", "Logística"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Impressora sem comunicação na rede"));

        Long chamadoId = chamadoRepository.findBySolicitanteId(solicitanteId).getFirst().getId();

        mockMvc.perform(patch("/api/chamados/{id}/status", chamadoId)
                        .param("status", "CONCLUIDO")
                        .param("tecnicoId", "2")
                        .param("solucao", "Driver atualizado e fila reiniciada."))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONCLUIDO"))
                .andExpect(jsonPath("$.dataEncerramento").isNotEmpty());
    }
}
