package com.infinitestack.ontology.service;

import com.infinitestack.ontology.dao.OntologyEntityDao;
import com.infinitestack.ontology.dao.OntologyRelationDao;
import com.infinitestack.ontology.dto.OntologyEntityDto;
import com.infinitestack.ontology.dto.OntologyRelationDto;
import com.infinitestack.ontology.dto.OntologyRelationRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Relate / Constrain — ligar e validar relações entre conceitos.
 */
@Service
public class OntologyRelationService {

    private final OntologyRelationDao dao;
    private final OntologyEntityDao entityDao;

    public OntologyRelationService(OntologyRelationDao dao, OntologyEntityDao entityDao) {
        this.dao = dao;
        this.entityDao = entityDao;
    }

    /**
     * Relate — ligar feature a categoria, unidade, fonte, target, justificativa ou entidade observada.
     * Aplica Constrain: valida entidades, unicidade do objeto e status.
     */
    @Transactional
    public OntologyRelationDto relate(OntologyRelationRequest req) {
        constrain(req);
        return dao.insert(req);
    }

    @Transactional(readOnly = true)
    public Optional<OntologyRelationDto> findById(Long id) {
        return dao.findById(id);
    }

    @Transactional(readOnly = true)
    public List<OntologyRelationDto> findBySubject(Long subjectId) {
        return dao.findBySubject(subjectId);
    }

    @Transactional(readOnly = true)
    public List<OntologyRelationDto> findByPredicate(Long predicateId) {
        return dao.findByPredicate(predicateId);
    }

    @Transactional(readOnly = true)
    public List<OntologyRelationDto> findByObject(Long objectId) {
        return dao.findByObject(objectId);
    }

    @Transactional
    public OntologyRelationDto update(Long id, OntologyRelationRequest req) {
        requireExists(id);
        constrain(req);
        return dao.update(id, req);
    }

    /** Deprecate — marcar relação como obsoleta sem remover do histórico. */
    @Transactional
    public OntologyRelationDto deprecate(Long id) {
        requireExists(id);
        dao.updateStatus(id, "deprecated");
        return dao.findById(id).orElseThrow();
    }

    @Transactional
    public void delete(Long id) {
        requireExists(id);
        dao.delete(id);
    }

    /**
     * Constrain — garantir consistência semântica antes de persistir.
     * Verifica:
     *  1. Exatamente um dos campos object* está preenchido (reforça a constraint do banco).
     *  2. As entidades subject, predicate e object existem.
     *  3. Nenhuma das entidades envolvidas está deprecated.
     */
    private void constrain(OntologyRelationRequest req) {
        int objectCount = count(req.objectId()) + count(req.objectLiteral()) + count(req.objectJson());
        if (objectCount != 1) {
            throw new IllegalArgumentException(
                    "Exatamente um dos campos objectId, objectLiteral ou objectJson deve ser preenchido."
            );
        }

        OntologyEntityDto subject = entityDao.findById(req.subjectId())
                .orElseThrow(() -> new IllegalArgumentException("subject não encontrado: " + req.subjectId()));
        OntologyEntityDto predicate = entityDao.findById(req.predicateId())
                .orElseThrow(() -> new IllegalArgumentException("predicate não encontrado: " + req.predicateId()));

        if ("deprecated".equals(subject.status())) {
            throw new IllegalArgumentException("subject está deprecated: " + req.subjectId());
        }
        if ("deprecated".equals(predicate.status())) {
            throw new IllegalArgumentException("predicate está deprecated: " + req.predicateId());
        }
        if (!"property".equals(predicate.entityType())) {
            throw new IllegalArgumentException(
                    "O predicado deve ser uma entidade do tipo 'property', mas é: " + predicate.entityType()
            );
        }
        if (req.objectId() != null) {
            entityDao.findById(req.objectId())
                    .orElseThrow(() -> new IllegalArgumentException("object não encontrado: " + req.objectId()));
        }
    }

    private int count(Object val) {
        return (val != null && !(val instanceof String s && s.isBlank())) ? 1 : 0;
    }

    private void requireExists(Long id) {
        dao.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Relação não encontrada: id=" + id)
        );
    }
}
