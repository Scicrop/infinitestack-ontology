package com.infinitestack.ontology.dto;

import java.time.LocalDateTime;

/**
 * Representa um conceito/entidade ontológica.
 * entityType: class | property | individual | datatype | vocabulary
 * status:     active | deprecated | draft
 */
public record OntologyEntityDto(
        Long id,
        String uri,
        String code,
        String label,
        String entityType,
        Long parentId,
        String status,
        String description,
        String jsonDoc,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
