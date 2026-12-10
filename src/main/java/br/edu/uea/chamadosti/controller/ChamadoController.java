package br.edu.uea.chamadosti.controller;

import br.edu.uea.chamadosti.model.Chamado;
import br.edu.uea.chamadosti.model.Prioridade;
import br.edu.uea.chamadosti.model.StatusChamado;
import br.edu.uea.chamadosti.service.ChamadoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chamados")
public class ChamadoController {

    private final ChamadoService chamadoService;

    public ChamadoController(ChamadoService chamadoService) {
        this.chamadoService = chamadoService;
    }

    @GetMapping
    public ResponseEntity<List<Chamado>> listar(
            @RequestParam(required = false) StatusChamado status,
            @RequestParam(required = false) Prioridade prioridade,
            @RequestParam(required = false) String setor,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long solicitanteId
    ) {
        return ResponseEntity.ok(chamadoService.listar(status, prioridade, setor, categoriaId, solicitanteId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Chamado> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(chamadoService.buscarPorId(id));
    }

    @GetMapping("/protocolo/{protocolo}")
    public ResponseEntity<Chamado> buscarPorProtocolo(@PathVariable String protocolo) {
        return ResponseEntity.ok(chamadoService.buscarPorProtocolo(protocolo));
    }

    @PostMapping
    public ResponseEntity<Chamado> abrir(@Valid @RequestBody Chamado chamado) {
        return ResponseEntity.status(HttpStatus.CREATED).body(chamadoService.abrir(chamado));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Chamado> atualizar(@PathVariable Long id, @Valid @RequestBody Chamado chamado) {
        return ResponseEntity.ok(chamadoService.atualizar(id, chamado));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Chamado> alterarStatus(
            @PathVariable Long id,
            @RequestParam StatusChamado status,
            @RequestParam(required = false) Long tecnicoId,
            @RequestParam(required = false) String diagnostico,
            @RequestParam(required = false) String solucao
    ) {
        return ResponseEntity.ok(chamadoService.alterarStatus(id, status, tecnicoId, diagnostico, solucao));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        chamadoService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
