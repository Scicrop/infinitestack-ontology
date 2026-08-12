# Semantic Layer

The application uses Apache Jena as the semantic source of truth. The default
dataset is a persistent TDB2 dataset at `./data/tdb2`.

PostgreSQL remains available for editor metadata, diagrams and compatibility
with the existing relational API. RDF imports are written to TDB2 in full;
the relational index is populated as a secondary projection.

## Run locally

Set the PostgreSQL connection variables and start the application:

```bash
export DATABASE_URL=jdbc:postgresql://localhost:5432/ontology
export DATABASE_USERNAME=postgres
export DATABASE_PASSWORD=postgres
./mvnw spring-boot:run
```

Import Turtle:

```bash
curl -F file=@ontology.ttl http://localhost:8080/api/import/ttl
```

Run SPARQL SELECT:

```bash
curl -X POST http://localhost:8080/api/semantic/sparql \
  -H 'Content-Type: application/json' \
  -d '{"query":"SELECT * WHERE { ?s ?p ?o } LIMIT 20"}'
```

Validate the dataset against `src/main/resources/ontology/shapes.ttl`:

```bash
curl -X POST http://localhost:8080/api/semantic/validate
```

## Optional Fuseki

Fuseki must not open the same TDB2 directory while the Spring Boot process is
running. Stop the application first, then run:

```bash
docker compose -f docker-compose.fuseki.yml up
```

The dataset is exposed at `http://localhost:3030/ontology`.
