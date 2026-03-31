package com.infinitestack.ontology.service;

import com.infinitestack.ontology.dao.OntologyEntityDao;
import com.infinitestack.ontology.dao.OntologyRelationDao;
import com.infinitestack.ontology.dto.OntologyEntityDto;
import com.infinitestack.ontology.dto.OntologyRelationDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Infer — descobrir classificação implícita e relações derivadas.
 *
 * Operações:
 *  - ancestors / descendants: hierarquia via parent_id (CTE recursivo no banco)
 *  - inferredRelations: relações herdadas de ancestors
 *  - findPath: caminho entre dois conceitos via relações (BFS)
 *  - inferEntityType: tipo provável com base em relações de entrada
 */
@Service
public class OntologyInferenceService {

    private static final int MAX_PATH_DEPTH = 10;

    private final OntologyEntityDao entityDao;
    private final OntologyRelationDao relationDao;

    public OntologyInferenceService(OntologyEntityDao entityDao, OntologyRelationDao relationDao) {
        this.entityDao = entityDao;
        this.relationDao = relationDao;
    }

    /**
     * Retorna todos os ancestrais de um conceito (cadeia de parent_id para cima).
     */
    @Transactional(readOnly = true)
    public List<OntologyEntityDto> ancestors(Long entityId) {
        requireExists(entityId);
        return entityDao.findAncestors(entityId);
    }

    /**
     * Retorna todos os descendentes de um conceito (sub-árvore).
     */
    @Transactional(readOnly = true)
    public List<OntologyEntityDto> descendants(Long entityId) {
        requireExists(entityId);
        return entityDao.findDescendants(entityId);
    }

    /**
     * Relações inferidas: diretas + herdadas de todos os ancestrais.
     * Útil para raciocínio de herança de propriedades (OWL inheritance).
     */
    @Transactional(readOnly = true)
    public List<OntologyRelationDto> inferredRelations(Long entityId) {
        requireExists(entityId);
        return relationDao.findInferredBySubject(entityId);
    }

    /**
     * Caminho entre dois conceitos via relações (BFS, profundidade máx: 10 hops).
     * Retorna a lista de conceitos no caminho, ou lista vazia se não houver caminho.
     */
    @Transactional(readOnly = true)
    public List<OntologyEntityDto> findPath(Long fromId, Long toId) {
        requireExists(fromId);
        requireExists(toId);
        if (fromId.equals(toId)) return List.of(entityDao.findById(fromId).orElseThrow());

        // BFS
        Map<Long, Long> cameFrom = new HashMap<>();
        Queue<Long> queue = new ArrayDeque<>();
        queue.add(fromId);
        cameFrom.put(fromId, null);
        int depth = 0;

        while (!queue.isEmpty() && depth < MAX_PATH_DEPTH) {
            int levelSize = queue.size();
            depth++;
            for (int i = 0; i < levelSize; i++) {
                Long current = queue.poll();
                for (OntologyRelationDto rel : relationDao.findBySubject(current)) {
                    if (rel.objectId() == null) continue;
                    Long next = rel.objectId();
                    if (cameFrom.containsKey(next)) continue;
                    cameFrom.put(next, current);
                    if (next.equals(toId)) {
                        return reconstructPath(cameFrom, fromId, toId);
                    }
                    queue.add(next);
                }
            }
        }
        return Collections.emptyList();
    }

    /**
     * Infere o tipo provável de um conceito com base nas relações em que aparece como objeto.
     * Ex: se muitas relações apontam para ele com predicado "hasUnit", provavelmente é uma unidade.
     */
    @Transactional(readOnly = true)
    public Optional<String> inferEntityType(Long entityId) {
        requireExists(entityId);
        OntologyEntityDto entity = entityDao.findById(entityId).orElseThrow();
        // Tipo já definido explicitamente
        if (entity.entityType() != null) return Optional.of(entity.entityType());

        // Analisa relações de entrada para inferir
        List<OntologyRelationDto> incoming = relationDao.findByObject(entityId);
        if (incoming.isEmpty()) return Optional.empty();

        // Tenta inferir pelo predicate mais frequente
        Map<Long, Long> predicateFreq = new HashMap<>();
        for (OntologyRelationDto rel : incoming) {
            predicateFreq.merge(rel.predicateId(), 1L, Long::sum);
        }
        Long dominantPredicate = predicateFreq.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        if (dominantPredicate == null) return Optional.empty();

        return entityDao.findById(dominantPredicate)
                .map(pred -> {
                    String code = pred.code() != null ? pred.code().toLowerCase() : "";
                    if (code.contains("unit") || code.contains("measure")) return "individual";
                    if (code.contains("type") || code.contains("class")) return "class";
                    if (code.contains("property") || code.contains("has")) return "property";
                    return null;
                });
    }

    private List<OntologyEntityDto> reconstructPath(Map<Long, Long> cameFrom, Long from, Long to) {
        List<Long> path = new ArrayList<>();
        Long cur = to;
        while (cur != null) {
            path.add(cur);
            cur = cameFrom.get(cur);
        }
        Collections.reverse(path);
        return path.stream()
                .map(id -> entityDao.findById(id).orElseThrow())
                .toList();
    }

    private void requireExists(Long id) {
        entityDao.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Entidade não encontrada: id=" + id)
        );
    }
}
