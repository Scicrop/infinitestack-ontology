package com.infinitestack.ontology.dto;

import java.time.LocalDateTime;

/**
 * Versão ontológica — rastreabilidade da evolução conceitual.
 */
public record OntologyVersionDto(
        Long id,
        String versionCode,
        String label,
        String description,
        LocalDateTime releasedAt,
        boolean isCurrent,
        String metadata
) {}
