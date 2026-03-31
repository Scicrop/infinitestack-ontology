package com.infinitestack.ontology.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Payload para Create / Update de entidade ontológica.
 */
public record OntologyEntityRequest(
        @NotBlank String uri,
        @NotBlank String code,
        @NotBlank String label,
        @NotBlank
        @Pattern(regexp = "class|property|individual|datatype|vocabulary",
                 message = "entityType deve ser: class, property, individual, datatype ou vocabulary")
        String entityType,
        Long parentId,
        @Pattern(regexp = "active|deprecated|draft",
                 message = "status deve ser: active, deprecated ou draft")
        String status,
        String description,
        String jsonDoc
) {}
