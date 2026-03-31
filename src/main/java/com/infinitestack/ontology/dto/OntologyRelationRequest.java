package com.infinitestack.ontology.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Payload para Relate — ligar sujeito a objeto via predicado.
 * Exatamente um dos campos objectId | objectLiteral | objectJson deve ser preenchido.
 */
public record OntologyRelationRequest(
        @NotNull Long subjectId,
        @NotNull Long predicateId,
        Long objectId,
        String objectLiteral,
        String objectJson,
        String languageCode,
        LocalDateTime validFrom,
        LocalDateTime validTo,
        String source,
        @DecimalMin("0.0") @DecimalMax("1.0") BigDecimal confidence
) {}
