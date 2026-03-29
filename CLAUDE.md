# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

InfiniteStack Ontology is an open semantic initiative to build a practical ontology for the agricultural domain and adjacent analytical layers. It provides a shared semantic model for agricultural entities, observations, variables, units, analytical datasets, transformations, derived features, ML targets, provenance, and governance.

The project is a Spring Boot web application (Java 21, packaged as WAR) that will serve and expose ontology files. The actual ontology artifacts (Turtle, OWL, JSON-LD) are planned but not yet created — the repo currently has foundational Spring Boot scaffolding.

## Build & Run Commands

```bash
# Build
./mvnw clean install

# Run the application
./mvnw spring-boot:run

# Run all tests
./mvnw test

# Run a single test class
./mvnw test -Dtest=OntologyApplicationTests

# Package as WAR
./mvnw clean package
```

## Architecture

**Main package:** `com.infinitestack.ontology`
- `OntologyApplication` — Spring Boot entry point
- `ServletInitializer` — WAR deployment support for external servlet containers

**Planned ontology module structure** (per README roadmap, not yet implemented as files):

| Module | Purpose |
|--------|---------|
| Core | Foundational classes and shared abstractions |
| Domain | Agricultural entities: Farm, FieldPlot, Season, Crop, Pest, Organization |
| Observation | Observable properties, features of interest, measurements (aligned with SSN/SOSA) |
| Analytics | Analytical variables, targets, feature sets, grains, roles |
| Provenance | Source systems, tables, columns, transformations, data lineage |
| Governance | Justifications, quality constraints, explainability documentation |
| Units | Units, quantities, compatibility mappings (aligned with QUDT/OM) |

**Ontology file formats** (planned): Turtle (`.ttl`), OWL, JSON-LD

**Aligned external standards:** AGROVOC, Crop Ontology, SSN/SOSA, QUDT, OM, ADAPT

## Frontend Stack

- **Template engine:** Thymeleaf (Spring Boot integration)
- **CSS framework:** Bootstrap 5.3 (latest stable) — all assets served locally, no external CDNs
- **JavaScript:** vanilla JS only — no jQuery, no external JS libraries
- **Responsive:** all pages must be mobile-friendly using Bootstrap's grid and responsive utilities
- Bootstrap and any other static assets go under `src/main/resources/static/` and are referenced via Thymeleaf's `@{/...}` syntax

## Key Design Principles

- **Practicality over purity**: optimized for data engineering and ML workflows, not just academic modeling
- **Reuse**: extends AGROVOC, SSN/SOSA, QUDT rather than reinventing them
- **5-layer separation**: Domain ontology → Observation → Analytical → Provenance/Transformation → Governance/Explainability
- **Distinction between taxonomy and ontology**: this project defines relationships, roles, constraints, and provenance — not just labels
