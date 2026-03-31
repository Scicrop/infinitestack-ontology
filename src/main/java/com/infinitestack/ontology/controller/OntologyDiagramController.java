package com.infinitestack.ontology.controller;

import com.infinitestack.ontology.dto.OntologyDiagramDto;
import com.infinitestack.ontology.dto.OntologyDiagramRequest;
import com.infinitestack.ontology.service.OntologyDiagramService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST — Diagrams: named canvas snapshots (layout over the ontology graph).
 *
 * POST   /api/diagrams        → Create
 * GET    /api/diagrams        → List all
 * GET    /api/diagrams/{id}   → Get by id
 * PUT    /api/diagrams/{id}   → Update (save current canvas state)
 * DELETE /api/diagrams/{id}   → Delete
 */
@RestController
@RequestMapping("/api/diagrams")
public class OntologyDiagramController {

    private final OntologyDiagramService service;

    public OntologyDiagramController(OntologyDiagramService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<OntologyDiagramDto> create(@Valid @RequestBody OntologyDiagramRequest req) {
        return ResponseEntity.status(201).body(service.create(req));
    }

    @GetMapping
    public List<OntologyDiagramDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<OntologyDiagramDto> findById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public OntologyDiagramDto update(@PathVariable Long id, @Valid @RequestBody OntologyDiagramRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
