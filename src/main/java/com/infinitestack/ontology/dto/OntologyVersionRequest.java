package com.infinitestack.ontology.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public record OntologyVersionRequest(
        @NotBlank String versionCode,
        String label,
        String description,
        LocalDateTime releasedAt,
        Boolean isCurrent,
        String metadata
) {}
