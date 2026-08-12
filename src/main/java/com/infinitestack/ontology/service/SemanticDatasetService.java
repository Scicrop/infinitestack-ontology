package com.infinitestack.ontology.service;

import org.apache.jena.query.Dataset;
import org.apache.jena.query.Query;
import org.apache.jena.query.QueryExecution;
import org.apache.jena.query.QueryFactory;
import org.apache.jena.query.QuerySolution;
import org.apache.jena.query.ReadWrite;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.RDFNode;
import org.apache.jena.riot.RDFDataMgr;
import org.apache.jena.shacl.ShaclValidator;
import org.apache.jena.shacl.ValidationReport;
import org.apache.jena.rdf.model.InfModel;
import org.apache.jena.reasoner.ReasonerRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SemanticDatasetService {

    private final Dataset dataset;
    private final String shapesLocation;

    public SemanticDatasetService(
            Dataset dataset,
            @Value("${ontology.semantic.shapes-location}") String shapesLocation) {
        this.dataset = dataset;
        this.shapesLocation = shapesLocation;
    }

    public long importModel(Model model) {
        return inWriteTransaction(() -> {
            dataset.getDefaultModel().add(model);
            return model.size();
        });
    }

    public long importTurtle(InputStream inputStream) {
        return inWriteTransaction(() -> {
            Model model = ModelFactory.createDefaultModel();
            RDFDataMgr.read(model, inputStream, org.apache.jena.riot.Lang.TURTLE);
            dataset.getDefaultModel().add(model);
            return model.size();
        });
    }

    public List<Map<String, Object>> select(String sparql) {
        Query query = QueryFactory.create(sparql);
        if (!query.isSelectType()) {
            throw new IllegalArgumentException("Only SELECT queries are allowed");
        }
        return inReadTransaction(() -> {
            List<Map<String, Object>> rows = new ArrayList<>();
            try (QueryExecution execution = QueryExecution.dataset(dataset).query(query).build()) {
                var variables = query.getResultVars();
                var results = execution.execSelect();
                while (results.hasNext()) {
                    QuerySolution solution = results.nextSolution();
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (String variable : variables) {
                        RDFNode value = solution.get(variable);
                        row.put(variable, value == null ? null : value.toString());
                    }
                    rows.add(row);
                }
            }
            return rows;
        });
    }

    public String construct(String sparql) {
        Query query = QueryFactory.create(sparql);
        if (!query.isConstructType() && !query.isDescribeType()) {
            throw new IllegalArgumentException("Only CONSTRUCT or DESCRIBE queries are allowed");
        }
        return inReadTransaction(() -> {
            try (QueryExecution execution = QueryExecution.dataset(dataset).query(query).build()) {
                Model result = query.isConstructType() ? execution.execConstruct() : execution.execDescribe();
                java.io.StringWriter writer = new java.io.StringWriter();
                result.write(writer, "TURTLE");
                return writer.toString();
            }
        });
    }

    public ValidationReport validate() {
        return inReadTransaction(() -> {
            Model shapes = loadShapes();
            return ShaclValidator.get().validate(shapes.getGraph(), dataset.getDefaultModel().getGraph());
        });
    }

    private Model loadShapes() {
        try {
            if (shapesLocation.startsWith("classpath:")) {
                try (InputStream input = new ClassPathResource(
                        shapesLocation.substring("classpath:".length())).getInputStream()) {
                    Model shapes = ModelFactory.createDefaultModel();
                    RDFDataMgr.read(shapes, input, org.apache.jena.riot.Lang.TURTLE);
                    return shapes;
                }
            }
            return RDFDataMgr.loadModel(shapesLocation);
        } catch (Exception e) {
            throw new IllegalStateException("Could not load SHACL shapes: " + shapesLocation, e);
        }
    }

    public Model inferredModel() {
        return inReadTransaction(() -> {
            InfModel inferred = ModelFactory.createInfModel(
                    ReasonerRegistry.getOWLReasoner(), dataset.getDefaultModel());
            return ModelFactory.createDefaultModel().add(inferred);
        });
    }

    public long tripleCount() {
        return inReadTransaction(() -> dataset.getDefaultModel().size());
    }

    private <T> T inReadTransaction(java.util.function.Supplier<T> action) {
        dataset.begin(ReadWrite.READ);
        try {
            T result = action.get();
            dataset.commit();
            return result;
        } catch (RuntimeException e) {
            dataset.abort();
            throw e;
        } finally {
            dataset.end();
        }
    }

    private <T> T inWriteTransaction(java.util.function.Supplier<T> action) {
        dataset.begin(ReadWrite.WRITE);
        try {
            T result = action.get();
            dataset.commit();
            return result;
        } catch (RuntimeException e) {
            dataset.abort();
            throw e;
        } finally {
            dataset.end();
        }
    }
}
