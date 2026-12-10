package br.edu.uea.chamadosti.service;

import br.edu.uea.chamadosti.model.Categoria;
import br.edu.uea.chamadosti.model.Chamado;
import br.edu.uea.chamadosti.model.Equipe;
import br.edu.uea.chamadosti.model.Prioridade;
import br.edu.uea.chamadosti.model.StatusChamado;
import br.edu.uea.chamadosti.model.Usuario;
import br.edu.uea.chamadosti.repository.CategoriaRepository;
import br.edu.uea.chamadosti.repository.ChamadoRepository;
import br.edu.uea.chamadosti.repository.EquipeRepository;
import br.edu.uea.chamadosti.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ChamadoService {

    private static final DateTimeFormatter PROTOCOLO_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final ChamadoRepository chamadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final EquipeRepository equipeRepository;

    public ChamadoService(
            ChamadoRepository chamadoRepository,
            UsuarioRepository usuarioRepository,
            CategoriaRepository categoriaRepository,
            EquipeRepository equipeRepository
    ) {
        this.chamadoRepository = chamadoRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.equipeRepository = equipeRepository;
    }

    @Transactional(readOnly = true)
    public List<Chamado> listar(
            StatusChamado status,
            Prioridade prioridade,
            String setor,
            Long categoriaId,
            Long solicitanteId
    ) {
        return chamadoRepository.findAll().stream()
                .filter(c -> status == null || c.getStatus() == status)
                .filter(c -> prioridade == null || c.getPrioridade() == prioridade)
                .filter(c -> setor == null || setor.isBlank()
                        || c.getSetor().toLowerCase().contains(setor.trim().toLowerCase()))
                .filter(c -> categoriaId == null
                        || (c.getCategoria() != null && categoriaId.equals(c.getCategoria().getId())))
                .filter(c -> solicitanteId == null
                        || (c.getSolicitante() != null && solicitanteId.equals(c.getSolicitante().getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public Chamado buscarPorId(Long id) {
        return chamadoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chamado não encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public Chamado buscarPorProtocolo(String protocolo) {
        return chamadoRepository.findByProtocolo(protocolo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Protocolo não encontrado: " + protocolo));
    }

    @Transactional
    public Chamado abrir(Chamado chamado) {
        Usuario solicitante = resolverUsuarioObrigatorio(chamado.getSolicitante(), "Solicitante");
        Categoria categoria = resolverCategoriaObrigatoria(chamado.getCategoria());
        Usuario tecnico = resolverUsuarioOpcional(chamado.getTecnico(), "Técnico");

        Equipe equipe;
        if (chamado.getEquipe() != null && chamado.getEquipe().getId() != null) {
            equipe = equipeRepository.findById(chamado.getEquipe().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipe não encontrada."));
        } else {
            equipe = categoria.getEquipeResponsavel();
        }

        chamado.setId(null);
        chamado.setProtocolo(gerarProtocolo());
        chamado.setTitulo(chamado.getTitulo().trim());
        chamado.setDescricao(chamado.getDescricao().trim());
        chamado.setSetor(chamado.getSetor().trim());
        chamado.setStatus(StatusChamado.ABERTO);
        chamado.setDataAbertura(LocalDateTime.now());
        chamado.setSolicitante(solicitante);
        chamado.setTecnico(tecnico);
        chamado.setCategoria(categoria);
        chamado.setEquipe(equipe);

        return chamadoRepository.save(chamado);
    }

    @Transactional
    public Chamado atualizar(Long id, Chamado dados) {
        Chamado existente = buscarPorId(id);
        existente.setTitulo(dados.getTitulo().trim());
        existente.setDescricao(dados.getDescricao().trim());
        existente.setEquipamento(dados.getEquipamento());
        existente.setSetor(dados.getSetor().trim());
        existente.setPrioridade(dados.getPrioridade());
        existente.setDiagnostico(dados.getDiagnostico());
        existente.setSolucao(dados.getSolucao());

        if (dados.getCategoria() != null && dados.getCategoria().getId() != null) {
            Categoria categoria = resolverCategoriaObrigatoria(dados.getCategoria());
            existente.setCategoria(categoria);
            if (dados.getEquipe() == null) {
                existente.setEquipe(categoria.getEquipeResponsavel());
            }
        }
        if (dados.getTecnico() != null && dados.getTecnico().getId() != null) {
            existente.setTecnico(resolverUsuarioOpcional(dados.getTecnico(), "Técnico"));
        }
        if (dados.getStatus() != null) {
            atualizarStatusInterno(existente, dados.getStatus());
        }
        return chamadoRepository.save(existente);
    }

    @Transactional
    public Chamado alterarStatus(Long id, StatusChamado novoStatus, Long tecnicoId, String diagnostico, String solucao) {
        Chamado existente = buscarPorId(id);
        if (tecnicoId != null) {
            Usuario tecnico = usuarioRepository.findById(tecnicoId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Técnico não encontrado: " + tecnicoId));
            existente.setTecnico(tecnico);
        }
        if (diagnostico != null && !diagnostico.isBlank()) {
            existente.setDiagnostico(diagnostico.trim());
        }
        if (solucao != null && !solucao.isBlank()) {
            existente.setSolucao(solucao.trim());
        }
        atualizarStatusInterno(existente, novoStatus);
        return chamadoRepository.save(existente);
    }

    @Transactional
    public void remover(Long id) {
        Chamado existente = buscarPorId(id);
        chamadoRepository.delete(existente);
    }

    private void atualizarStatusInterno(Chamado chamado, StatusChamado novoStatus) {
        chamado.setStatus(novoStatus);
        if (novoStatus == StatusChamado.CONCLUIDO) {
            chamado.setDataEncerramento(LocalDateTime.now());
        } else if (novoStatus == StatusChamado.REABERTO) {
            chamado.setDataEncerramento(null);
            chamado.setTecnico(null);
        }
    }

    private String gerarProtocolo() {
        String prefixo = "CH-" + LocalDate.now().format(PROTOCOLO_DATE) + "-";
        long proximo = chamadoRepository.countByProtocoloStartingWith(prefixo) + 1;
        return prefixo + String.format("%04d", proximo);
    }

    private Usuario resolverUsuarioObrigatorio(Usuario ref, String papel) {
        if (ref == null || ref.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, papel + " (id) é obrigatório.");
        }
        return usuarioRepository.findById(ref.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, papel + " não encontrado: " + ref.getId()));
    }

    private Usuario resolverUsuarioOpcional(Usuario ref, String papel) {
        if (ref == null || ref.getId() == null) {
            return null;
        }
        return usuarioRepository.findById(ref.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, papel + " não encontrado: " + ref.getId()));
    }

    private Categoria resolverCategoriaObrigatoria(Categoria ref) {
        if (ref == null || ref.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categoria (id) é obrigatória.");
        }
        return categoriaRepository.findById(ref.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada: " + ref.getId()));
    }
}
