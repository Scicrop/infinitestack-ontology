package com.infinitestack.ontology.dto;

import jakarta.validation.constraints.NotBlank;

public record OntologySchemaRequest(
        @NotBlank String code,
        @NotBlank String label,
        String description,
        String metadata
) {}
