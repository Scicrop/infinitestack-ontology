package com.infinitestack.ontology.controller;

import com.infinitestack.ontology.dto.OntologyVersionDto;
import com.infinitestack.ontology.dto.OntologyVersionRequest;
import com.infinitestack.ontology.service.OntologyVersionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST — Version (rastreabilidade da evolução conceitual).
 *
 * POST /api/versions              → criar nova versão
 * GET  /api/versions              → listar todas
 * GET  /api/versions/current      → versão ativa
 * GET  /api/versions/{id}         → por id
 * PUT  /api/versions/{id}         → atualizar
 * PUT  /api/versions/{id}/current → promover como current
 * DELETE /api/versions/{id}       → remover
 */
@RestController
@RequestMapping("/api/versions")
public class OntologyVersionController {

    private final OntologyVersionService service;

    public OntologyVersionController(OntologyVersionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<OntologyVersionDto> create(@Valid @RequestBody OntologyVersionRequest req) {
        return ResponseEntity.status(201).body(service.create(req));
    }

    @GetMapping
    public List<OntologyVersionDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/current")
    public ResponseEntity<OntologyVersionDto> findCurrent() {
        return service.findCurrent()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OntologyVersionDto> findById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public OntologyVersionDto update(@PathVariable Long id, @Valid @RequestBody OntologyVersionRequest req) {
        return service.update(id, req);
    }

    @PutMapping("/{id}/current")
    public OntologyVersionDto setCurrent(@PathVariable Long id) {
        return service.setCurrent(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
