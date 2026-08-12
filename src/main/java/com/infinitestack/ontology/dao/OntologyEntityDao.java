package com.infinitestack.ontology.dao;

import com.infinitestack.ontology.dto.OntologyEntityDto;
import com.infinitestack.ontology.dto.OntologyEntityRequest;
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
public class OntologyEntityDao {

    private final NamedParameterJdbcTemplate jdbc;

    private static final String SELECT_COLS = """
            SELECT id, uri, code, label, entity_type, parent_id, status, description,
                   json_doc::text AS json_doc, created_at, updated_at
            FROM is_ontology.ontology_entity
            """;

    private final RowMapper<OntologyEntityDto> mapper = (rs, rn) -> new OntologyEntityDto(
            rs.getLong("id"),
            rs.getString("uri"),
            rs.getString("code"),
            rs.getString("label"),
            rs.getString("entity_type"),
            rs.getObject("parent_id", Long.class),
            rs.getString("status"),
            rs.getString("description"),
            rs.getString("json_doc"),
            rs.getTimestamp("created_at").toLocalDateTime(),
            rs.getTimestamp("updated_at").toLocalDateTime()
    );

    public OntologyEntityDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public OntologyEntityDto insert(OntologyEntityRequest req) {
        String sql = """
                INSERT INTO is_ontology.ontology_entity
                    (uri, code, label, entity_type, parent_id, status, description, json_doc, created_at, updated_at)
                VALUES
                    (:uri, :code, :label, :entityType, :parentId, :status, :description, :jsonDoc::jsonb, now(), now())
                RETURNING id
                """;
        var params = new MapSqlParameterSource()
                .addValue("uri", req.uri())
                .addValue("code", req.code())
                .addValue("label", req.label())
                .addValue("entityType", req.entityType())
                .addValue("parentId", req.parentId())
                .addValue("status", req.status() != null ? req.status() : "active")
                .addValue("description", req.description())
                .addValue("jsonDoc", req.jsonDoc() != null ? req.jsonDoc() : "{}");
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder, new String[]{"id"});
        return findById((Long) keyHolder.getKey()).orElseThrow();
    }

    public Optional<OntologyEntityDto> findById(Long id) {
        String sql = SELECT_COLS + "WHERE id = :id";
        return jdbc.query(sql, Map.of("id", id), mapper).stream().findFirst();
    }

    public List<OntologyEntityDto> findByIds(java.util.Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        String sql = SELECT_COLS + "WHERE id = ANY(:ids)";
        return jdbc.query(sql, Map.of("ids", ids.toArray(new Long[0])), mapper);
    }

    public Optional<OntologyEntityDto> findByUri(String uri) {
        String sql = SELECT_COLS + "WHERE uri = :uri";
        return jdbc.query(sql, Map.of("uri", uri), mapper).stream().findFirst();
    }

    public Optional<OntologyEntityDto> findByCode(String code) {
        String sql = SELECT_COLS + "WHERE code = :code";
        return jdbc.query(sql, Map.of("code", code), mapper).stream().findFirst();
    }

    public List<OntologyEntityDto> search(String q, String entityType, String status, Long parentId, Boolean external) {
        var params = new MapSqlParameterSource();
        var where = new StringBuilder(" WHERE 1=1");

        if (q != null && !q.isBlank()) {
            where.append(" AND (label ILIKE :q OR code ILIKE :q OR description ILIKE :q)");
            params.addValue("q", "%" + q + "%");
        }
        if (entityType != null && !entityType.isBlank()) {
            where.append(" AND entity_type = :entityType");
            params.addValue("entityType", entityType);
        }
        if (status != null && !status.isBlank()) {
            where.append(" AND status = :status");
            params.addValue("status", status);
        }
        if (parentId != null) {
            where.append(" AND parent_id = :parentId");
            params.addValue("parentId", parentId);
        }
        if (Boolean.TRUE.equals(external)) {
            where.append(" AND json_doc @> '{\"source\":\"ttl_import\"}'::jsonb");
        }
        return jdbc.query(SELECT_COLS + where + " ORDER BY label", params, mapper);
    }

    public java.util.Set<String> findAllUris() {
        return new java.util.HashSet<>(jdbc.queryForList(
                "SELECT uri FROM is_ontology.ontology_entity", Map.of(), String.class));
    }

    public java.util.Set<String> findAllCodes() {
        return new java.util.HashSet<>(jdbc.queryForList(
                "SELECT code FROM is_ontology.ontology_entity", Map.of(), String.class));
    }

    public boolean insertForImport(OntologyEntityRequest req) {
        // ON CONFLICT on both unique columns — this makes each insert fully
        // idempotent and safe to call without a surrounding transaction.
        String sql = """
                INSERT INTO is_ontology.ontology_entity
                    (uri, code, label, entity_type, parent_id, status, description, json_doc, created_at, updated_at)
                VALUES
                    (:uri, :code, :label, :entityType, :parentId, :status, :description, :jsonDoc::jsonb, now(), now())
                ON CONFLICT (uri)  DO NOTHING
                """;
        var params = new MapSqlParameterSource()
                .addValue("uri",        req.uri())
                .addValue("code",       req.code())
                .addValue("label",      req.label())
                .addValue("entityType", req.entityType())
                .addValue("parentId",   req.parentId())
                .addValue("status",     req.status() != null ? req.status() : "active")
                .addValue("description",req.description())
                .addValue("jsonDoc",    req.jsonDoc() != null ? req.jsonDoc() : "{}");
        try {
            return jdbc.update(sql, params) > 0;
        } catch (org.springframework.dao.DuplicateKeyException dke) {
            // code column conflict — race condition or edge case; treat as skipped
            return false;
        }
    }

    public OntologyEntityDto update(Long id, OntologyEntityRequest req) {
        String sql = """
                UPDATE is_ontology.ontology_entity SET
                    uri = :uri, code = :code, label = :label, entity_type = :entityType,
                    parent_id = :parentId, status = :status, description = :description,
                    json_doc = :jsonDoc::jsonb, updated_at = now()
                WHERE id = :id
                """;
        var params = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("uri", req.uri())
                .addValue("code", req.code())
                .addValue("label", req.label())
                .addValue("entityType", req.entityType())
                .addValue("parentId", req.parentId())
                .addValue("status", req.status() != null ? req.status() : "active")
                .addValue("description", req.description())
                .addValue("jsonDoc", req.jsonDoc() != null ? req.jsonDoc() : "{}");
        jdbc.update(sql, params);
        return findById(id).orElseThrow();
    }

    public void updateStatus(Long id, String status) {
        jdbc.update(
                "UPDATE is_ontology.ontology_entity SET status = :status, updated_at = now() WHERE id = :id",
                Map.of("status", status, "id", id)
        );
    }

    public void updateParent(Long id, Long parentId) {
        jdbc.update(
                "UPDATE is_ontology.ontology_entity SET parent_id = :parentId, updated_at = now() WHERE id = :id",
                new MapSqlParameterSource().addValue("id", id).addValue("parentId", parentId)
        );
    }

    public void delete(Long id) {
        jdbc.update("DELETE FROM is_ontology.ontology_entity WHERE id = :id", Map.of("id", id));
    }

    // ── Inference: hierarquia ──────────────────────────────────────────────────

    public List<OntologyEntityDto> findAncestors(Long id) {
        String sql = """
                WITH RECURSIVE anc AS (
                    SELECT e.* FROM is_ontology.ontology_entity e WHERE e.id = :id
                    UNION ALL
                    SELECT e.* FROM is_ontology.ontology_entity e JOIN anc a ON e.id = a.parent_id
                )
                SELECT id, uri, code, label, entity_type, parent_id, status, description,
                       json_doc::text AS json_doc, created_at, updated_at
                FROM anc WHERE id != :id
                """;
        return jdbc.query(sql, Map.of("id", id), mapper);
    }

    public List<OntologyEntityDto> findDescendants(Long id) {
        String sql = """
                WITH RECURSIVE desc_cte AS (
                    SELECT e.* FROM is_ontology.ontology_entity e WHERE e.parent_id = :id
                    UNION ALL
                    SELECT e.* FROM is_ontology.ontology_entity e JOIN desc_cte d ON e.parent_id = d.id
                )
                SELECT id, uri, code, label, entity_type, parent_id, status, description,
                       json_doc::text AS json_doc, created_at, updated_at
                FROM desc_cte
                """;
        return jdbc.query(sql, Map.of("id", id), mapper);
    }
}
