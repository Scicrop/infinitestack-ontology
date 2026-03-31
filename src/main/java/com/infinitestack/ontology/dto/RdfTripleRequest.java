package com.infinitestack.ontology.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Payload para Align — publicar alinhamento com URIs externas (AGROVOC, QUDT, etc.).
 * Exatamente um dos campos objectUri | objectLiteral deve ser preenchido.
 */
public record RdfTripleRequest(
        @NotBlank String subjectUri,
        @NotBlank String predicateUri,
        String objectUri,
        String objectLiteral,
        String datatypeUri,
        String lang,
        String metadata
) {}
