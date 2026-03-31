package com.infinitestack.ontology.service;

import com.infinitestack.ontology.dao.OntologyVersionDao;
import com.infinitestack.ontology.dto.OntologyVersionDto;
import com.infinitestack.ontology.dto.OntologyVersionRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Version — rastreabilidade da evolução conceitual da ontologia.
 */
@Service
public class OntologyVersionService {

    private final OntologyVersionDao dao;

    public OntologyVersionService(OntologyVersionDao dao) {
        this.dao = dao;
    }

    @Transactional
    public OntologyVersionDto create(OntologyVersionRequest req) {
        dao.findAll().stream()
                .filter(v -> v.versionCode().equals(req.versionCode()))
                .findFirst()
                .ifPresent(v -> {
                    throw new IllegalArgumentException("version_code já existe: " + req.versionCode());
                });
        return dao.insert(req);
    }

    @Transactional(readOnly = true)
    public List<OntologyVersionDto> findAll() {
        return dao.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<OntologyVersionDto> findById(Long id) {
        return dao.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<OntologyVersionDto> findCurrent() {
        return dao.findCurrent();
    }

    @Transactional
    public OntologyVersionDto update(Long id, OntologyVersionRequest req) {
        requireExists(id);
        return dao.update(id, req);
    }

    /**
     * Version — promover versão como current, garantindo exclusividade.
     * Atomicamente desmarca todas as outras versões.
     */
    @Transactional
    public OntologyVersionDto setCurrent(Long id) {
        requireExists(id);
        dao.setCurrent(id);
        return dao.findById(id).orElseThrow();
    }

    @Transactional
    public void delete(Long id) {
        requireExists(id);
        dao.delete(id);
    }

    private void requireExists(Long id) {
        dao.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Versão não encontrada: id=" + id)
        );
    }
}
