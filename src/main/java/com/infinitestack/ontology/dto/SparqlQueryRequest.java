package com.infinitestack.ontology.dto;

import jakarta.validation.constraints.NotBlank;

public record SparqlQueryRequest(@NotBlank String query) {}
