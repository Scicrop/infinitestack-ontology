package com.infinitestack.ontology.dto;

import java.time.LocalDateTime;

public record OntologyDiagramDto(
        Long id,
        String name,
        String description,
        String canvasJson,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
