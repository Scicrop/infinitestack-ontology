package com.infinitestack.ontology.service;

import com.infinitestack.ontology.dao.OntologyEntityDao;
import com.infinitestack.ontology.dao.OntologyRelationDao;
import com.infinitestack.ontology.dto.OntologyEntityRequest;
import com.infinitestack.ontology.dto.OntologyRelationRequest;
import com.infinitestack.ontology.dto.TtlImportResult;
import org.apache.jena.rdf.model.*;
import org.apache.jena.vocabulary.OWL;
import org.apache.jena.vocabulary.RDF;
import org.apache.jena.vocabulary.RDFS;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.*;

@Service
public class TtlImportService {

    private final OntologyEntityDao entityDao;
    private final SemanticDatasetService semanticDataset;
    private final OntologyRelationDao relationDao;

    public TtlImportService(OntologyEntityDao entityDao, SemanticDatasetService semanticDataset,
                            OntologyRelationDao relationDao) {
        this.entityDao = entityDao;
        this.semanticDataset = semanticDataset;
        this.relationDao = relationDao;
    }

    /**
     * Propagation.NOT_SUPPORTED: runs outside any transaction.
     * Each entityDao.insertForImport() auto-commits independently.
     *
     * This is required because PostgreSQL marks the entire connection as
     * "aborted" on any constraint violation — with a single wrapping
     * transaction, one bad insert would silently roll back every other insert.
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public TtlImportResult importTurtle(InputStream inputStream, String filename) {
        Model model;
        try {
            model = ModelFactory.createDefaultModel();
            model.read(inputStream, "", "TURTLE");
        } catch (Exception e) {
            return new TtlImportResult(0, 0, 1,
                    List.of("Failed to parse TTL: " + e.getMessage()));
        }

        long triples = semanticDataset.importModel(model);

        String safeFilename = filename != null ? filename.replace("\"", "\\\"") : "unknown.ttl";
        String jsonDoc = "{\"source\":\"ttl_import\",\"origin\":\"" + safeFilename + "\"}";

        // Preload existing URIs and codes to resolve conflicts in-memory
        // (avoids per-entity SELECT queries; one read per set at startup)
        Set<String> existingUris  = entityDao.findAllUris();
        Set<String> existingCodes = entityDao.findAllCodes();

        int imported = 0, skipped = 0, errors = 0;
        List<String> messages = new ArrayList<>();

        // ── 1. Namespace prefixes → vocabulary entities ──────────────────
        for (Map.Entry<String, String> entry : model.getNsPrefixMap().entrySet()) {
            String prefix = entry.getKey();
            String ns     = entry.getValue();
            if (prefix.isBlank() || ns.isBlank()) continue;
            if (existingUris.contains(ns)) { skipped++; continue; }

            String code = uniqueCode(prefix, existingCodes);
            existingUris.add(ns);
            existingCodes.add(code);

            var req = new OntologyEntityRequest(ns, code, prefix, "vocabulary",
                    null, "active", "Namespace imported from " + safeFilename, jsonDoc);
            try {
                if (entityDao.insertForImport(req)) imported++;
                else skipped++;
            } catch (Exception e) {
                skipped++;
                log(messages, "ns:" + prefix, e);
            }
        }

        // ── 2. Named (non-blank) resources ──────────────────────────────
        ResIterator subjects = model.listSubjects();
        while (subjects.hasNext()) {
            Resource resource;
            try { resource = subjects.nextResource(); }
            catch (Exception e) { errors++; log(messages, "iter", e); continue; }

            if (resource.isAnon()) continue;
            String uri = resource.getURI();
            if (uri == null || uri.isBlank()) continue;
            if (existingUris.contains(uri)) { skipped++; continue; }

            String entityType  = resolveEntityType(resource);
            String label       = getLabel(resource, uri);
            String localName   = getLocalName(uri);
            if (localName.isBlank()) { skipped++; continue; }

            String code        = uniqueCode(localName, existingCodes);
            String description = getComment(resource);

            // Reserve URI and code in our in-memory sets before the insert
            // so subsequent loop iterations don't re-use them.
            existingUris.add(uri);
            existingCodes.add(code);

            var req = new OntologyEntityRequest(uri, code, label, entityType,
                    null, "active", description, jsonDoc);
            try {
                if (entityDao.insertForImport(req)) imported++;
                else skipped++;
            } catch (Exception e) {
                errors++;
                log(messages, localName, e);
            }
        }

        int relations = importRelations(model, existingUris, messages);
        messages.add("Semantic dataset triples imported: " + triples);
        messages.add("Relational projection relations: " + relations);
        return new TtlImportResult(imported, skipped, errors, messages);
    }

    private int importRelations(Model model, Set<String> knownUris, List<String> messages) {
        int imported = 0;
        StmtIterator statements = model.listStatements();
        while (statements.hasNext()) {
            Statement statement = statements.nextStatement();
            if (!statement.getSubject().isURIResource()
                    || !statement.getPredicate().isURIResource()) continue;

            Long subjectId = entityDao.findByUri(statement.getSubject().getURI()).map(e -> e.id()).orElse(null);
            Long predicateId = entityDao.findByUri(statement.getPredicate().getURI()).map(e -> e.id()).orElse(null);
            if (subjectId == null || predicateId == null) continue;

            Long objectId = null;
            String objectLiteral = null;
            String language = null;
            String objectJson = null;
            if (statement.getObject().isURIResource()) {
                objectId = entityDao.findByUri(statement.getObject().asResource().getURI())
                        .map(e -> e.id()).orElse(null);
                if (objectId == null) continue;
            } else if (statement.getObject().isLiteral()) {
                Literal literal = statement.getObject().asLiteral();
                objectLiteral = literal.getLexicalForm();
                language = literal.getLanguage();
            } else {
                objectJson = "{\"blankNode\":true}";
            }

            OntologyRelationRequest request = new OntologyRelationRequest(
                    subjectId, predicateId, objectId, objectLiteral, objectJson,
                    language, null, null, "ttl_import", null);
            try {
                if (relationDao.insertForImport(request)) imported++;
            } catch (Exception e) {
                log(messages, "relation", e);
            }

            if (RDFS.subClassOf.getURI().equals(statement.getPredicate().getURI()) && objectId != null) {
                entityDao.updateParent(subjectId, objectId);
            }
        }
        return imported;
    }

    // ── helpers ─────────────────────────────────────────────────────────

    private void log(List<String> messages, String ctx, Exception e) {
        if (messages.size() < 20) messages.add(ctx + ": " + e.getMessage());
    }

    private String resolveEntityType(Resource resource) {
        StmtIterator types = resource.listProperties(RDF.type);
        while (types.hasNext()) {
            RDFNode typeNode = types.nextStatement().getObject();
            if (!typeNode.isURIResource()) continue;
            String typeUri = typeNode.asResource().getURI();
            if (OWL.Class.getURI().equals(typeUri) || RDFS.Class.getURI().equals(typeUri))
                return "class";
            if (OWL.ObjectProperty.getURI().equals(typeUri)
                    || OWL.DatatypeProperty.getURI().equals(typeUri)
                    || OWL.AnnotationProperty.getURI().equals(typeUri)
                    || RDF.Property.getURI().equals(typeUri))
                return "property";
            if (OWL.Ontology.getURI().equals(typeUri))
                return "vocabulary";
        }
        return "individual";
    }

    private String getLabel(Resource resource, String uri) {
        StmtIterator labels = resource.listProperties(RDFS.label);
        String fallback = null;
        while (labels.hasNext()) {
            Statement s = labels.nextStatement();
            try {
                Literal lit = s.getLiteral();
                String lang = lit.getLanguage();
                String val  = lit.getString();
                if (val == null || val.isBlank()) continue;
                if (lang == null || lang.isEmpty() || lang.startsWith("en")) return val;
                if (fallback == null) fallback = val;
            } catch (Exception ignore) {}
        }
        return fallback != null ? fallback : getLocalName(uri);
    }

    private String getComment(Resource resource) {
        if (!resource.hasProperty(RDFS.comment)) return null;
        try { return resource.getProperty(RDFS.comment).getString(); }
        catch (Exception e) { return null; }
    }

    private String getLocalName(String uri) {
        int hash  = uri.lastIndexOf('#');
        if (hash >= 0 && hash < uri.length() - 1) return uri.substring(hash + 1);
        int slash = uri.lastIndexOf('/');
        if (slash >= 0 && slash < uri.length() - 1) return uri.substring(slash + 1);
        return uri;
    }

    private String uniqueCode(String base, Set<String> existing) {
        if (!existing.contains(base)) return base;
        for (int i = 2; i < 10_000; i++) {
            String candidate = base + "_" + i;
            if (!existing.contains(candidate)) return candidate;
        }
        return base + "_" + Long.toHexString(System.nanoTime());
    }
}
