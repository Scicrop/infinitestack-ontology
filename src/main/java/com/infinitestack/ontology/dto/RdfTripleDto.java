package com.infinitestack.ontology.dto;

/**
 * Tripla RDF bruta — usada para alinhamento com ontologias externas (Align).
 */
public record RdfTripleDto(
        Long id,
        String subjectUri,
        String predicateUri,
        String objectUri,
        String objectLiteral,
        String datatypeUri,
        String lang,
        String metadata
) {}
