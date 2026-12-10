package br.edu.uea.chamadosti.service;

import br.edu.uea.chamadosti.model.Equipe;
import br.edu.uea.chamadosti.repository.EquipeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EquipeService {

    private final EquipeRepository equipeRepository;

    public EquipeService(EquipeRepository equipeRepository) {
        this.equipeRepository = equipeRepository;
    }

    @Transactional(readOnly = true)
    public List<Equipe> listarTodas(boolean apenasAtivas) {
        return apenasAtivas ? equipeRepository.findByAtivaTrue() : equipeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Equipe buscarPorId(Long id) {
        return equipeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipe não encontrada: " + id));
    }

    @Transactional
    public Equipe criar(Equipe equipe) {
        if (equipeRepository.existsByNomeIgnoreCase(equipe.getNome().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma equipe com este nome.");
        }
        equipe.setId(null);
        equipe.setNome(equipe.getNome().trim());
        equipe.setSetor(equipe.getSetor().trim());
        return equipeRepository.save(equipe);
    }

    @Transactional
    public Equipe atualizar(Long id, Equipe dados) {
        Equipe existente = buscarPorId(id);
        existente.setNome(dados.getNome().trim());
        existente.setSetor(dados.getSetor().trim());
        existente.setAtiva(dados.isAtiva());
        return equipeRepository.save(existente);
    }

    @Transactional
    public void remover(Long id) {
        Equipe existente = buscarPorId(id);
        equipeRepository.delete(existente);
    }
}
