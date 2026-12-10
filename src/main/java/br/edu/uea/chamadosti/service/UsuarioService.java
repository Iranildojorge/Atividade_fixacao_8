package br.edu.uea.chamadosti.service;

import br.edu.uea.chamadosti.model.Equipe;
import br.edu.uea.chamadosti.model.PerfilUsuario;
import br.edu.uea.chamadosti.model.Usuario;
import br.edu.uea.chamadosti.repository.EquipeRepository;
import br.edu.uea.chamadosti.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final EquipeRepository equipeRepository;

    public UsuarioService(UsuarioRepository usuarioRepository, EquipeRepository equipeRepository) {
        this.usuarioRepository = usuarioRepository;
        this.equipeRepository = equipeRepository;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarTodos(String setor, PerfilUsuario perfil) {
        if (setor != null && !setor.isBlank()) {
            return usuarioRepository.findBySetorContainingIgnoreCase(setor.trim());
        }
        if (perfil != null) {
            return usuarioRepository.findByPerfil(perfil);
        }
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado: " + id));
    }

    @Transactional
    public Usuario criar(Usuario usuario) {
        String matricula = usuario.getMatricula().trim();
        String email = usuario.getEmail().trim().toLowerCase();

        if (usuarioRepository.existsByMatriculaIgnoreCase(matricula)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Matrícula já cadastrada.");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }

        usuario.setId(null);
        usuario.setNome(usuario.getNome().trim());
        usuario.setMatricula(matricula);
        usuario.setEmail(email);
        usuario.setSetor(usuario.getSetor().trim());
        usuario.setEquipe(resolverEquipe(usuario.getEquipe()));
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario atualizar(Long id, Usuario dados) {
        Usuario existente = buscarPorId(id);
        existente.setNome(dados.getNome().trim());
        existente.setEmail(dados.getEmail().trim().toLowerCase());
        existente.setSetor(dados.getSetor().trim());
        existente.setContato(dados.getContato());
        existente.setPerfil(dados.getPerfil());
        existente.setAtivo(dados.isAtivo());
        existente.setEquipe(resolverEquipe(dados.getEquipe()));
        return usuarioRepository.save(existente);
    }

    @Transactional
    public void remover(Long id) {
        Usuario existente = buscarPorId(id);
        usuarioRepository.delete(existente);
    }

    private Equipe resolverEquipe(Equipe equipe) {
        if (equipe == null || equipe.getId() == null) {
            return null;
        }
        return equipeRepository.findById(equipe.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipe não encontrada: " + equipe.getId()));
    }
}
