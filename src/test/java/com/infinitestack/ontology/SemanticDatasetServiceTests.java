package com.infinitestack.ontology;

import com.infinitestack.ontology.service.SemanticDatasetService;
import org.apache.jena.query.Dataset;
import org.apache.jena.query.DatasetFactory;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SemanticDatasetServiceTests {

    @Test
    void importsAndQueriesRdf() {
        Dataset dataset = DatasetFactory.createTxnMem();
        SemanticDatasetService service = new SemanticDatasetService(dataset, "classpath:ontology/shapes.ttl");

        service.importTurtle(new java.io.ByteArrayInputStream("""
                @prefix ex: <https://example.test/> .
                ex:Crop a <http://www.w3.org/2002/07/owl#Class> .
                ex:Sugarcane a ex:Crop .
                """.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

        var rows = service.select("""
                PREFIX ex: <https://example.test/>
                SELECT ?subject WHERE { ?subject a ex:Crop }
                """);

        assertEquals(1, rows.size());
        assertEquals(Map.of("subject", "https://example.test/Sugarcane"), rows.get(0));
        assertEquals(2, service.tripleCount());
    }

    @Test
    void validatesAgainstShacl() {
        Dataset dataset = DatasetFactory.createTxnMem();
        SemanticDatasetService service = new SemanticDatasetService(dataset, "classpath:ontology/shapes.ttl");

        service.importTurtle(new java.io.ByteArrayInputStream("""
                @prefix ex: <https://infinitestack.scicrop.com/ontology/> .
                ex:Rainfall a ex:AnalyticalVariable .
                """.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

        assertFalse(service.validate().conforms());
    }

    @Test
    void infersSubclassRelationshipWithOwlReasoner() {
        Dataset dataset = DatasetFactory.createTxnMem();
        SemanticDatasetService service = new SemanticDatasetService(dataset, "classpath:ontology/shapes.ttl");

        service.importTurtle(new java.io.ByteArrayInputStream("""
                @prefix ex: <https://example.test/> .
                @prefix rdfs: <http://www.w3.org/2000/01/rdf-schema#> .
                ex:Sugarcane rdfs:subClassOf ex:Crop .
                ex:Field1 a ex:Sugarcane .
                """.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

        String inferred = service.inferredModel().toString();
        assertTrue(inferred.contains("Field1"));
        assertTrue(inferred.contains("Crop"));
    }
}
