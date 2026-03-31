package com.infinitestack.ontology.service;

import com.infinitestack.ontology.dao.RdfTripleDao;
import com.infinitestack.ontology.dto.RdfTripleDto;
import com.infinitestack.ontology.dto.RdfTripleRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Align — publicar alinhamento com ontologias externas (AGROVOC, QUDT, SOSA, etc.)
 * para evitar isolamento e facilitar interoperabilidade.
 */
@Service
public class RdfTripleService {

    private final RdfTripleDao dao;

    public RdfTripleService(RdfTripleDao dao) {
        this.dao = dao;
    }

    /**
     * Align — registrar que um conceito interno é equivalente / mapeado a uma URI externa.
     */
    @Transactional
    public RdfTripleDto align(RdfTripleRequest req) {
        boolean hasObject = (req.objectUri() != null && !req.objectUri().isBlank());
        boolean hasLiteral = (req.objectLiteral() != null && !req.objectLiteral().isBlank());
        if (hasObject == hasLiteral) {
            throw new IllegalArgumentException(
                    "Exatamente um dos campos objectUri ou objectLiteral deve ser preenchido."
            );
        }
        return dao.insert(req);
    }

    @Transactional(readOnly = true)
    public Optional<RdfTripleDto> findById(Long id) {
        return dao.findById(id);
    }

    @Transactional(readOnly = true)
    public List<RdfTripleDto> findBySubjectUri(String subjectUri) {
        return dao.findBySubjectUri(subjectUri);
    }

    @Transactional(readOnly = true)
    public List<RdfTripleDto> findByPredicateUri(String predicateUri) {
        return dao.findByPredicateUri(predicateUri);
    }

    @Transactional(readOnly = true)
    public List<RdfTripleDto> search(String subject, String predicate, String object) {
        return dao.search(subject, predicate, object);
    }

    @Transactional
    public void delete(Long id) {
        dao.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Triple não encontrada: id=" + id)
        );
        dao.delete(id);
    }
}
