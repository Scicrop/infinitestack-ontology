package com.infinitestack.ontology.dto;

import java.util.List;

public record TtlImportResult(int imported, int skipped, int errors, List<String> messages) {}
