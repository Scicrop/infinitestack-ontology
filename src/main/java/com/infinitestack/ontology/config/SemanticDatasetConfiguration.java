package com.infinitestack.ontology.config;

import org.apache.jena.query.Dataset;
import org.apache.jena.tdb2.TDB2Factory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class SemanticDatasetConfiguration {

    @Bean(destroyMethod = "close")
    Dataset semanticDataset(
            @Value("${ontology.semantic.dataset-directory}") String directory) {
        try {
            Files.createDirectories(Path.of(directory));
        } catch (Exception e) {
            throw new IllegalStateException("Could not create RDF dataset directory: " + directory, e);
        }
        return TDB2Factory.connectDataset(directory);
    }
}
