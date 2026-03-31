package com.infinitestack.ontology.dto;

import jakarta.validation.constraints.NotBlank;

public record OntologyDiagramRequest(
        @NotBlank String name,
        String description,
        @NotBlank String canvasJson
) {}
