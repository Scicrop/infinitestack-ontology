package com.infinitestack.ontology.service;

import com.infinitestack.ontology.dao.OntologySchemaDao;
import com.infinitestack.ontology.dto.OntologySchemaDto;
import com.infinitestack.ontology.dto.OntologySchemaRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class OntologySchemaService {

    private final OntologySchemaDao dao;

    public OntologySchemaService(OntologySchemaDao dao) {
        this.dao = dao;
    }

    @Transactional
    public OntologySchemaDto create(OntologySchemaRequest req) {
        dao.findByCode(req.code()).ifPresent(s -> {
            throw new IllegalArgumentException("Schema code já existe: " + req.code());
        });
        return dao.insert(req);
    }

    @Transactional(readOnly = true)
    public List<OntologySchemaDto> findAll() {
        return dao.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<OntologySchemaDto> findById(Long id) {
        return dao.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<OntologySchemaDto> findByCode(String code) {
        return dao.findByCode(code);
    }

    @Transactional
    public OntologySchemaDto update(Long id, OntologySchemaRequest req) {
        requireExists(id);
        return dao.update(id, req);
    }

    @Transactional
    public void delete(Long id) {
        requireExists(id);
        dao.delete(id);
    }

    private void requireExists(Long id) {
        dao.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Schema não encontrado: id=" + id)
        );
    }
}
