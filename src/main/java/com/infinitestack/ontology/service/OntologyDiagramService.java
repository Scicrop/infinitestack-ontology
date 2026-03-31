package com.infinitestack.ontology.service;

import com.infinitestack.ontology.dao.OntologyDiagramDao;
import com.infinitestack.ontology.dto.OntologyDiagramDto;
import com.infinitestack.ontology.dto.OntologyDiagramRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class OntologyDiagramService {

    private final OntologyDiagramDao dao;

    public OntologyDiagramService(OntologyDiagramDao dao) {
        this.dao = dao;
    }

    @Transactional
    public OntologyDiagramDto create(OntologyDiagramRequest req) {
        return dao.insert(req);
    }

    @Transactional(readOnly = true)
    public Optional<OntologyDiagramDto> findById(Long id) {
        return dao.findById(id);
    }

    @Transactional(readOnly = true)
    public List<OntologyDiagramDto> findAll() {
        return dao.findAll();
    }

    @Transactional
    public OntologyDiagramDto update(Long id, OntologyDiagramRequest req) {
        dao.findById(id).orElseThrow(() -> new IllegalArgumentException("Diagram not found: " + id));
        return dao.update(id, req);
    }

    @Transactional
    public void delete(Long id) {
        dao.findById(id).orElseThrow(() -> new IllegalArgumentException("Diagram not found: " + id));
        dao.delete(id);
    }
}
