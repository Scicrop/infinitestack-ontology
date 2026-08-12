package com.infinitestack.ontology.controller;

import com.infinitestack.ontology.dto.SemanticValidationResult;
import com.infinitestack.ontology.dto.SparqlQueryRequest;
import com.infinitestack.ontology.service.SemanticDatasetService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/semantic")
public class SemanticDatasetController {

    private final SemanticDatasetService service;

    public SemanticDatasetController(SemanticDatasetService service) {
        this.service = service;
    }

    @GetMapping("/stats")
    public Map<String, Long> stats() {
        return Map.of("triples", service.tripleCount());
    }

    @PostMapping("/sparql")
    public List<Map<String, Object>> select(@Valid @RequestBody SparqlQueryRequest request) {
        return service.select(request.query());
    }

    @PostMapping(value = "/construct", produces = "text/turtle")
    public ResponseEntity<String> construct(@Valid @RequestBody SparqlQueryRequest request) {
        return ResponseEntity.ok()
                .contentType(MediaType.valueOf("text/turtle"))
                .body(service.construct(request.query()));
    }

    @PostMapping("/validate")
    public SemanticValidationResult validate() {
        var report = service.validate();
        java.io.StringWriter writer = new java.io.StringWriter();
        report.getModel().write(writer, "TURTLE");
        return new SemanticValidationResult(report.conforms(), writer.toString());
    }

    @GetMapping(value = "/inferred", produces = "text/turtle")
    public ResponseEntity<String> inferred() {
        var model = service.inferredModel();
        java.io.StringWriter writer = new java.io.StringWriter();
        model.write(writer, "TURTLE");
        return ResponseEntity.ok()
                .contentType(MediaType.valueOf("text/turtle"))
                .body(writer.toString());
    }
}
