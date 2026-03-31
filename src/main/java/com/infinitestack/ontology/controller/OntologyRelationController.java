package com.infinitestack.ontology.controller;

import com.infinitestack.ontology.dto.OntologyRelationDto;
import com.infinitestack.ontology.dto.OntologyRelationRequest;
import com.infinitestack.ontology.service.OntologyRelationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST — Relate / Constrain / Deprecate de relações entre conceitos.
 *
 * POST   /api/relations                        → Relate (criar ligação semântica)
 * GET    /api/relations/{id}                   → Read
 * GET    /api/relations/by-subject/{subjectId} → Relações de saída de um conceito
 * GET    /api/relations/by-predicate/{predId}  → Relações com determinado predicado
 * GET    /api/relations/by-object/{objectId}   → Relações de entrada em um conceito
 * PUT    /api/relations/{id}                   → Update
 * DELETE /api/relations/{id}                   → Delete
 * PATCH  /api/relations/{id}/deprecate         → Deprecate
 */
@RestController
@RequestMapping("/api/relations")
public class OntologyRelationController {

    private final OntologyRelationService service;

    public OntologyRelationController(OntologyRelationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<OntologyRelationDto> relate(@Valid @RequestBody OntologyRelationRequest req) {
        return ResponseEntity.status(201).body(service.relate(req));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OntologyRelationDto> findById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-subject/{subjectId}")
    public List<OntologyRelationDto> bySubject(@PathVariable Long subjectId) {
        return service.findBySubject(subjectId);
    }

    @GetMapping("/by-predicate/{predicateId}")
    public List<OntologyRelationDto> byPredicate(@PathVariable Long predicateId) {
        return service.findByPredicate(predicateId);
    }

    @GetMapping("/by-object/{objectId}")
    public List<OntologyRelationDto> byObject(@PathVariable Long objectId) {
        return service.findByObject(objectId);
    }

    @PutMapping("/{id}")
    public OntologyRelationDto update(@PathVariable Long id, @Valid @RequestBody OntologyRelationRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/deprecate")
    public OntologyRelationDto deprecate(@PathVariable Long id) {
        return service.deprecate(id);
    }
}
