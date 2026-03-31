package com.infinitestack.ontology.controller;

import com.infinitestack.ontology.dto.OntologyEntityDto;
import com.infinitestack.ontology.dto.OntologyEntityRequest;
import com.infinitestack.ontology.service.OntologyEntityService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST — Create / Read / Update / Delete / Deprecate de entidades ontológicas.
 *
 * POST   /api/entities              → Create
 * GET    /api/entities/{id}         → Read por id
 * GET    /api/entities/by-uri       → Read por URI
 * GET    /api/entities/by-code      → Read por code
 * GET    /api/entities/search       → Query (texto, tipo, status, parentId)
 * PUT    /api/entities/{id}         → Update
 * DELETE /api/entities/{id}         → Delete (físico)
 * PATCH  /api/entities/{id}/deprecate → Deprecate
 * PATCH  /api/entities/{id}/activate  → Reativar
 */
@RestController
@RequestMapping("/api/entities")
public class OntologyEntityController {

    private final OntologyEntityService service;

    public OntologyEntityController(OntologyEntityService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<OntologyEntityDto> create(@Valid @RequestBody OntologyEntityRequest req) {
        return ResponseEntity.status(201).body(service.create(req));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OntologyEntityDto> findById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/batch")
    public List<OntologyEntityDto> findByIds(@RequestParam List<Long> ids) {
        return service.findByIds(ids);
    }

    @GetMapping("/by-uri")
    public ResponseEntity<OntologyEntityDto> findByUri(@RequestParam String uri) {
        return service.findByUri(uri)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-code")
    public ResponseEntity<OntologyEntityDto> findByCode(@RequestParam String code) {
        return service.findByCode(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public List<OntologyEntityDto> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long parentId,
            @RequestParam(required = false) Boolean external) {
        return service.search(q, entityType, status, parentId, external);
    }

    @PutMapping("/{id}")
    public OntologyEntityDto update(@PathVariable Long id, @Valid @RequestBody OntologyEntityRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/deprecate")
    public OntologyEntityDto deprecate(@PathVariable Long id) {
        return service.deprecate(id);
    }

    @PatchMapping("/{id}/activate")
    public OntologyEntityDto activate(@PathVariable Long id) {
        return service.activate(id);
    }
}
