package com.infinitestack.ontology.controller;

import com.infinitestack.ontology.dto.RdfTripleDto;
import com.infinitestack.ontology.dto.RdfTripleRequest;
import com.infinitestack.ontology.service.RdfTripleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST — Align (publicar alinhamentos RDF com ontologias externas).
 *
 * POST   /api/triples              → Align: registrar tripla de alinhamento
 * GET    /api/triples/{id}         → Read
 * GET    /api/triples/by-subject   → por subject URI
 * GET    /api/triples/by-predicate → por predicate URI
 * GET    /api/triples/search       → busca livre
 * DELETE /api/triples/{id}         → remover alinhamento
 */
@RestController
@RequestMapping("/api/triples")
public class RdfTripleController {

    private final RdfTripleService service;

    public RdfTripleController(RdfTripleService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<RdfTripleDto> align(@Valid @RequestBody RdfTripleRequest req) {
        return ResponseEntity.status(201).body(service.align(req));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RdfTripleDto> findById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-subject")
    public List<RdfTripleDto> bySubject(@RequestParam String uri) {
        return service.findBySubjectUri(uri);
    }

    @GetMapping("/by-predicate")
    public List<RdfTripleDto> byPredicate(@RequestParam String uri) {
        return service.findByPredicateUri(uri);
    }

    @GetMapping("/search")
    public List<RdfTripleDto> search(
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String predicate,
            @RequestParam(required = false) String object) {
        return service.search(subject, predicate, object);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
