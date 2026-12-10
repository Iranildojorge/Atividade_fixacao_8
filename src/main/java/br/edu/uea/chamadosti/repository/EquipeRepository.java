package br.edu.uea.chamadosti.repository;

import br.edu.uea.chamadosti.model.Equipe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EquipeRepository extends JpaRepository<Equipe, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    List<Equipe> findByAtivaTrue();
}
