package br.edu.uea.chamadosti.repository;

import br.edu.uea.chamadosti.model.Chamado;
import br.edu.uea.chamadosti.model.Prioridade;
import br.edu.uea.chamadosti.model.StatusChamado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChamadoRepository extends JpaRepository<Chamado, Long> {

    Optional<Chamado> findByProtocolo(String protocolo);

    List<Chamado> findByStatus(StatusChamado status);

    List<Chamado> findByPrioridade(Prioridade prioridade);

    List<Chamado> findBySetorContainingIgnoreCase(String setor);

    List<Chamado> findBySolicitanteId(Long solicitanteId);

    List<Chamado> findByCategoriaId(Long categoriaId);

    long countByProtocoloStartingWith(String prefixo);
}
