package br.edu.uea.chamadosti.repository;

import br.edu.uea.chamadosti.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    List<Categoria> findByAtivaTrue();

    List<Categoria> findByEquipeResponsavelId(Long equipeId);
}
