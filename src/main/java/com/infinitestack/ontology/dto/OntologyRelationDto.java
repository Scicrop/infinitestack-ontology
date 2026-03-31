package com.infinitestack.ontology.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Tripla enriquecida: subject --predicate--> object (entity | literal | json).
 * Exatamente um dos três campos object* estará não-nulo (restrição do banco).
 */
public record OntologyRelationDto(
        Long id,
        Long subjectId,
        Long predicateId,
        Long objectId,
        String objectLiteral,
        String objectJson,
        String languageCode,
        LocalDateTime validFrom,
        LocalDateTime validTo,
        String source,
        BigDecimal confidence,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
