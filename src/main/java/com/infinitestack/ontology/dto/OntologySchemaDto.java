package com.infinitestack.ontology.dto;

/**
 * Namespace / schema semântico (ex: agro, sosa, qudt).
 */
public record OntologySchemaDto(
        Long id,
        String code,
        String label,
        String description,
        String metadata
) {}
