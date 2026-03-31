package com.infinitestack.ontology.controller;

import com.infinitestack.ontology.dto.OntologyEntityDto;
import com.infinitestack.ontology.dto.OntologyRelationDto;
import com.infinitestack.ontology.service.OntologyEntityService;
import com.infinitestack.ontology.service.OntologyInferenceService;
import com.infinitestack.ontology.service.OntologyRelationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST — Query / Infer
 * Ponto central para operações de consulta semântica e inferência.
 *
 * GET /api/query/infer/{id}/ancestors          → Infer: ancestrais hierárquicos
 * GET /api/query/infer/{id}/descendants         → Infer: descendentes hierárquicos
 * GET /api/query/infer/{id}/relations           → Infer: relações herdadas (diretas + de ancestors)
 * GET /api/query/infer/{id}/type               → Infer: tipo inferido por relações
 * GET /api/query/path?from=&to=                → Query: caminho entre dois conceitos
 * GET /api/query/search?q=&entityType=&status= → Query: busca livre cross-domain
 * GET /api/query/incoming/{entityId}            → Query: quem aponta para este conceito
 */
@RestController
@RequestMapping("/api/query")
public class OntologyQueryController {

    private final OntologyInferenceService inference;
    private final OntologyEntityService entities;
    private final OntologyRelationService relations;

    public OntologyQueryController(
            OntologyInferenceService inference,
            OntologyEntityService entities,
            OntologyRelationService relations) {
        this.inference = inference;
        this.entities = entities;
        this.relations = relations;
    }

    /** Infer — todos os ancestrais de um conceito na hierarquia. */
    @GetMapping("/infer/{id}/ancestors")
    public List<OntologyEntityDto> ancestors(@PathVariable Long id) {
        return inference.ancestors(id);
    }

    /** Infer — todos os descendentes (sub-árvore) de um conceito. */
    @GetMapping("/infer/{id}/descendants")
    public List<OntologyEntityDto> descendants(@PathVariable Long id) {
        return inference.descendants(id);
    }

    /**
     * Infer — relações herdadas: as diretas do conceito mais as de todos os seus ancestrais.
     * Análogo à herança de propriedades em OWL.
     */
    @GetMapping("/infer/{id}/relations")
    public List<OntologyRelationDto> inferredRelations(@PathVariable Long id) {
        return inference.inferredRelations(id);
    }

    /**
     * Infer — tipo inferido a partir de padrões de relações de entrada.
     * Retorna o tipo inferido ou 404 se não for possível inferir.
     */
    @GetMapping("/infer/{id}/type")
    public ResponseEntity<Map<String, String>> inferType(@PathVariable Long id) {
        return inference.inferEntityType(id)
                .map(t -> ResponseEntity.ok(Map.of("entityId", id.toString(), "inferredType", t)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Query — caminho entre dois conceitos via grafo de relações (BFS, max 10 hops).
     * Lista vazia = sem caminho encontrado.
     */
    @GetMapping("/path")
    public List<OntologyEntityDto> findPath(@RequestParam Long from, @RequestParam Long to) {
        return inference.findPath(from, to);
    }

    /**
     * Query — busca semântica livre: texto, tipo e status.
     * Adequado para UI, notebooks e documentação automática.
     */
    @GetMapping("/search")
    public List<OntologyEntityDto> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long parentId) {
        return entities.search(q, entityType, status, parentId, null);
    }

    /**
     * Query — todas as relações em que este conceito aparece como objeto (incoming edges).
     * Útil para saber "quem usa esta unidade?" ou "quem pertence a esta categoria?".
     */
    @GetMapping("/incoming/{entityId}")
    public List<OntologyRelationDto> incoming(@PathVariable Long entityId) {
        return relations.findByObject(entityId);
    }
}
