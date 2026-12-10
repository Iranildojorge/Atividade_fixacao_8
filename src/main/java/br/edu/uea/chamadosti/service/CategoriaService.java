package br.edu.uea.chamadosti.service;

import br.edu.uea.chamadosti.model.Categoria;
import br.edu.uea.chamadosti.model.Equipe;
import br.edu.uea.chamadosti.repository.CategoriaRepository;
import br.edu.uea.chamadosti.repository.EquipeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final EquipeRepository equipeRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, EquipeRepository equipeRepository) {
        this.categoriaRepository = categoriaRepository;
        this.equipeRepository = equipeRepository;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listarTodas(boolean apenasAtivas) {
        return apenasAtivas ? categoriaRepository.findByAtivaTrue() : categoriaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada: " + id));
    }

    @Transactional
    public Categoria criar(Categoria categoria) {
        if (categoriaRepository.existsByNomeIgnoreCase(categoria.getNome().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma categoria com este nome.");
        }
        categoria.setId(null);
        categoria.setNome(categoria.getNome().trim());
        categoria.setEquipeResponsavel(resolverEquipe(categoria.getEquipeResponsavel()));
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Categoria atualizar(Long id, Categoria dados) {
        Categoria existente = buscarPorId(id);
        existente.setNome(dados.getNome().trim());
        existente.setDescricao(dados.getDescricao());
        existente.setAtiva(dados.isAtiva());
        existente.setEquipeResponsavel(resolverEquipe(dados.getEquipeResponsavel()));
        return categoriaRepository.save(existente);
    }

    @Transactional
    public void remover(Long id) {
        Categoria existente = buscarPorId(id);
        categoriaRepository.delete(existente);
    }

    private Equipe resolverEquipe(Equipe equipe) {
        if (equipe == null || equipe.getId() == null) {
            return null;
        }
        return equipeRepository.findById(equipe.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipe responsável não encontrada: " + equipe.getId()));
    }
}
