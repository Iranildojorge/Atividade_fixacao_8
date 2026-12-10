package br.edu.uea.chamadosti.controller;

import br.edu.uea.chamadosti.model.Equipe;
import br.edu.uea.chamadosti.service.EquipeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/equipes")
public class EquipeController {

    private final EquipeService equipeService;

    public EquipeController(EquipeService equipeService) {
        this.equipeService = equipeService;
    }

    @GetMapping
    public ResponseEntity<List<Equipe>> listar(
            @RequestParam(defaultValue = "false") boolean apenasAtivas
    ) {
        return ResponseEntity.ok(equipeService.listarTodas(apenasAtivas));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Equipe> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(equipeService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<Equipe> criar(@Valid @RequestBody Equipe equipe) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipeService.criar(equipe));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Equipe> atualizar(@PathVariable Long id, @Valid @RequestBody Equipe equipe) {
        return ResponseEntity.ok(equipeService.atualizar(id, equipe));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        equipeService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
