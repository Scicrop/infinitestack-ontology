package com.infinitestack.ontology.dao;

import com.infinitestack.ontology.dto.OntologyRelationDto;
import com.infinitestack.ontology.dto.OntologyRelationRequest;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class OntologyRelationDao {

    private final NamedParameterJdbcTemplate jdbc;

    private static final String SELECT_COLS = """
            SELECT id, subject_id, predicate_id, object_id, object_literal,
                   object_json::text AS object_json, language_code,
                   valid_from, valid_to, source, confidence, status, created_at, updated_at
            FROM is_ontology.ontology_relation
            """;

    private final RowMapper<OntologyRelationDto> mapper = (rs, rn) -> new OntologyRelationDto(
            rs.getLong("id"),
            rs.getLong("subject_id"),
            rs.getLong("predicate_id"),
            rs.getObject("object_id", Long.class),
            rs.getString("object_literal"),
            rs.getString("object_json"),
            rs.getString("language_code"),
            rs.getTimestamp("valid_from") != null ? rs.getTimestamp("valid_from").toLocalDateTime() : null,
            rs.getTimestamp("valid_to") != null ? rs.getTimestamp("valid_to").toLocalDateTime() : null,
            rs.getString("source"),
            rs.getBigDecimal("confidence"),
            rs.getString("status"),
            rs.getTimestamp("created_at").toLocalDateTime(),
            rs.getTimestamp("updated_at").toLocalDateTime()
    );

    public OntologyRelationDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public OntologyRelationDto insert(OntologyRelationRequest req) {
        String sql = """
                INSERT INTO is_ontology.ontology_relation
                    (subject_id, predicate_id, object_id, object_literal, object_json,
                     language_code, valid_from, valid_to, source, confidence, status, created_at, updated_at)
                VALUES
                    (:subjectId, :predicateId, :objectId, :objectLiteral, :objectJson::jsonb,
                     :languageCode, :validFrom, :validTo, :source, :confidence, 'active', now(), now())
                RETURNING id
                """;
        var params = toParams(req);
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder, new String[]{"id"});
        return findById((Long) keyHolder.getKey()).orElseThrow();
    }

    public boolean insertForImport(OntologyRelationRequest req) {
        String sql = """
                INSERT INTO is_ontology.ontology_relation
                    (subject_id, predicate_id, object_id, object_literal, object_json,
                     language_code, source, status, created_at, updated_at)
                SELECT :subjectId, :predicateId, :objectId, :objectLiteral, :objectJson::jsonb,
                       :languageCode, :source, 'active', now(), now()
                WHERE NOT EXISTS (
                    SELECT 1 FROM is_ontology.ontology_relation
                    WHERE subject_id = :subjectId
                      AND predicate_id = :predicateId
                      AND object_id IS NOT DISTINCT FROM :objectId
                      AND object_literal IS NOT DISTINCT FROM :objectLiteral
                      AND object_json IS NOT DISTINCT FROM :objectJson::jsonb
                )
                """;
        return jdbc.update(sql, toParams(req)) > 0;
    }

    public Optional<OntologyRelationDto> findById(Long id) {
        return jdbc.query(SELECT_COLS + "WHERE id = :id", Map.of("id", id), mapper).stream().findFirst();
    }

    public List<OntologyRelationDto> findBySubject(Long subjectId) {
        return jdbc.query(SELECT_COLS + "WHERE subject_id = :id", Map.of("id", subjectId), mapper);
    }

    public List<OntologyRelationDto> findByPredicate(Long predicateId) {
        return jdbc.query(SELECT_COLS + "WHERE predicate_id = :id", Map.of("id", predicateId), mapper);
    }

    public List<OntologyRelationDto> findByObject(Long objectId) {
        return jdbc.query(SELECT_COLS + "WHERE object_id = :id", Map.of("id", objectId), mapper);
    }

    /**
     * Relações herdadas: do próprio conceito + todos os ancestrais (Infer).
     */
    public List<OntologyRelationDto> findInferredBySubject(Long subjectId) {
        String sql = """
                WITH RECURSIVE anc AS (
                    SELECT id FROM is_ontology.ontology_entity WHERE id = :id
                    UNION ALL
                    SELECT e.id FROM is_ontology.ontology_entity e JOIN anc a ON e.id = a.parent_id
                )
                SELECT r.id, r.subject_id, r.predicate_id, r.object_id, r.object_literal,
                       r.object_json::text AS object_json, r.language_code,
                       r.valid_from, r.valid_to, r.source, r.confidence, r.status, r.created_at, r.updated_at
                FROM is_ontology.ontology_relation r
                JOIN anc ON r.subject_id = anc.id
                WHERE r.status = 'active'
                """;
        return jdbc.query(sql, Map.of("id", subjectId), mapper);
    }

    public OntologyRelationDto update(Long id, OntologyRelationRequest req) {
        String sql = """
                UPDATE is_ontology.ontology_relation SET
                    subject_id = :subjectId, predicate_id = :predicateId,
                    object_id = :objectId, object_literal = :objectLiteral,
                    object_json = :objectJson::jsonb, language_code = :languageCode,
                    valid_from = :validFrom, valid_to = :validTo, source = :source,
                    confidence = :confidence, updated_at = now()
                WHERE id = :id
                """;
        var params = toParams(req).addValue("id", id);
        jdbc.update(sql, params);
        return findById(id).orElseThrow();
    }

    public void updateStatus(Long id, String status) {
        jdbc.update(
                "UPDATE is_ontology.ontology_relation SET status = :status, updated_at = now() WHERE id = :id",
                Map.of("status", status, "id", id)
        );
    }

    public void delete(Long id) {
        jdbc.update("DELETE FROM is_ontology.ontology_relation WHERE id = :id", Map.of("id", id));
    }

    private MapSqlParameterSource toParams(OntologyRelationRequest req) {
        return new MapSqlParameterSource()
                .addValue("subjectId", req.subjectId())
                .addValue("predicateId", req.predicateId())
                .addValue("objectId", req.objectId())
                .addValue("objectLiteral", req.objectLiteral())
                .addValue("objectJson", req.objectJson())
                .addValue("languageCode", req.languageCode())
                .addValue("validFrom", req.validFrom() != null ? Timestamp.valueOf(req.validFrom()) : null)
                .addValue("validTo", req.validTo() != null ? Timestamp.valueOf(req.validTo()) : null)
                .addValue("source", req.source())
                .addValue("confidence", req.confidence());
    }
}
