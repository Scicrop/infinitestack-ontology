package com.infinitestack.ontology.controller;

import com.infinitestack.ontology.dto.OntologySchemaDto;
import com.infinitestack.ontology.dto.OntologySchemaRequest;
import com.infinitestack.ontology.service.OntologySchemaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST — Namespaces/schemas semânticos (agro, sosa, qudt…).
 */
@RestController
@RequestMapping("/api/schemas")
public class OntologySchemaController {

    private final OntologySchemaService service;

    public OntologySchemaController(OntologySchemaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<OntologySchemaDto> create(@Valid @RequestBody OntologySchemaRequest req) {
        return ResponseEntity.status(201).body(service.create(req));
    }

    @GetMapping
    public List<OntologySchemaDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<OntologySchemaDto> findById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-code")
    public ResponseEntity<OntologySchemaDto> findByCode(@RequestParam String code) {
        return service.findByCode(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public OntologySchemaDto update(@PathVariable Long id, @Valid @RequestBody OntologySchemaRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
