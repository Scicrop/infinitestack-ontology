package com.infinitestack.ontology.service;

import com.infinitestack.ontology.dao.OntologyEntityDao;
import com.infinitestack.ontology.dto.OntologyEntityDto;
import com.infinitestack.ontology.dto.OntologyEntityRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Create / Read / Update / Delete / Deprecate de conceitos ontológicos.
 */
@Service
public class OntologyEntityService {

    private final OntologyEntityDao dao;

    public OntologyEntityService(OntologyEntityDao dao) {
        this.dao = dao;
    }

    /** Create — cadastrar novo conceito ou variável. */
    @Transactional
    public OntologyEntityDto create(OntologyEntityRequest req) {
        validateNoDuplicate(req.uri(), req.code());
        return dao.insert(req);
    }

    /** Read — por id. */
    @Transactional(readOnly = true)
    public Optional<OntologyEntityDto> findById(Long id) {
        return dao.findById(id);
    }

    /** Read — batch por lista de ids (usado ao restaurar diagrams). */
    @Transactional(readOnly = true)
    public List<OntologyEntityDto> findByIds(java.util.Collection<Long> ids) {
        return dao.findByIds(ids);
    }

    /** Read — por URI (lookup semântico). */
    @Transactional(readOnly = true)
    public Optional<OntologyEntityDto> findByUri(String uri) {
        return dao.findByUri(uri);
    }

    /** Read — por código curto. */
    @Transactional(readOnly = true)
    public Optional<OntologyEntityDto> findByCode(String code) {
        return dao.findByCode(code);
    }

    /**
     * Query — busca por texto, tipo e status.
     * Suporta UI, notebooks e APIs.
     */
    @Transactional(readOnly = true)
    public List<OntologyEntityDto> search(String q, String entityType, String status, Long parentId, Boolean external) {
        return dao.search(q, entityType, status, parentId, external);
    }

    /** Update — atualizar definição de conceito (governança semântica). */
    @Transactional
    public OntologyEntityDto update(Long id, OntologyEntityRequest req) {
        requireExists(id);
        return dao.update(id, req);
    }

    /**
     * Deprecate — retirar conceito sem apagar histórico.
     * Conceitos deprecated ainda aparecem em consultas mas não são usados em novos modelos.
     */
    @Transactional
    public OntologyEntityDto deprecate(Long id) {
        requireExists(id);
        dao.updateStatus(id, "deprecated");
        return dao.findById(id).orElseThrow();
    }

    /** Reativar conceito previamente deprecado. */
    @Transactional
    public OntologyEntityDto activate(Long id) {
        requireExists(id);
        dao.updateStatus(id, "active");
        return dao.findById(id).orElseThrow();
    }

    /**
     * Delete — remoção física. Preferir deprecate para manutenção normal.
     * Use apenas para conceitos em draft ou duplicados confirmados.
     */
    @Transactional
    public void delete(Long id) {
        requireExists(id);
        dao.delete(id);
    }

    private void requireExists(Long id) {
        dao.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Entidade não encontrada: id=" + id)
        );
    }

    private void validateNoDuplicate(String uri, String code) {
        dao.findByUri(uri).ifPresent(e -> {
            throw new IllegalArgumentException("URI já cadastrada: " + uri);
        });
        dao.findByCode(code).ifPresent(e -> {
            throw new IllegalArgumentException("Code já cadastrado: " + code);
        });
    }
}
