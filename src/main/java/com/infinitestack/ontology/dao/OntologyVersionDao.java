package com.infinitestack.ontology.dao;

import com.infinitestack.ontology.dto.OntologyVersionDto;
import com.infinitestack.ontology.dto.OntologyVersionRequest;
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
public class OntologyVersionDao {

    private final NamedParameterJdbcTemplate jdbc;

    private static final String SELECT_COLS = """
            SELECT id, version_code, label, description, released_at,
                   is_current, metadata::text AS metadata
            FROM is_ontology.ontology_version
            """;

    private final RowMapper<OntologyVersionDto> mapper = (rs, rn) -> new OntologyVersionDto(
            rs.getLong("id"),
            rs.getString("version_code"),
            rs.getString("label"),
            rs.getString("description"),
            rs.getTimestamp("released_at") != null ? rs.getTimestamp("released_at").toLocalDateTime() : null,
            rs.getBoolean("is_current"),
            rs.getString("metadata")
    );

    public OntologyVersionDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public OntologyVersionDto insert(OntologyVersionRequest req) {
        String sql = """
                INSERT INTO is_ontology.ontology_version
                    (version_code, label, description, released_at, is_current, metadata)
                VALUES
                    (:versionCode, :label, :description, :releasedAt, :isCurrent, :metadata::jsonb)
                RETURNING id
                """;
        var params = toParams(req);
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder, new String[]{"id"});
        return findById((Long) keyHolder.getKey()).orElseThrow();
    }

    public List<OntologyVersionDto> findAll() {
        return jdbc.query(SELECT_COLS + "ORDER BY released_at DESC NULLS LAST", Map.of(), mapper);
    }

    public Optional<OntologyVersionDto> findById(Long id) {
        return jdbc.query(SELECT_COLS + "WHERE id = :id", Map.of("id", id), mapper).stream().findFirst();
    }

    public Optional<OntologyVersionDto> findCurrent() {
        return jdbc.query(SELECT_COLS + "WHERE is_current = true", Map.of(), mapper).stream().findFirst();
    }

    public OntologyVersionDto update(Long id, OntologyVersionRequest req) {
        String sql = """
                UPDATE is_ontology.ontology_version SET
                    version_code = :versionCode, label = :label, description = :description,
                    released_at = :releasedAt, is_current = :isCurrent, metadata = :metadata::jsonb
                WHERE id = :id
                """;
        jdbc.update(sql, toParams(req).addValue("id", id));
        return findById(id).orElseThrow();
    }

    /** Garante que apenas uma versão seja current (Version operation). */
    public void setCurrent(Long id) {
        jdbc.update("UPDATE is_ontology.ontology_version SET is_current = false", Map.of());
        jdbc.update("UPDATE is_ontology.ontology_version SET is_current = true WHERE id = :id", Map.of("id", id));
    }

    public void delete(Long id) {
        jdbc.update("DELETE FROM is_ontology.ontology_version WHERE id = :id", Map.of("id", id));
    }

    private MapSqlParameterSource toParams(OntologyVersionRequest req) {
        return new MapSqlParameterSource()
                .addValue("versionCode", req.versionCode())
                .addValue("label", req.label())
                .addValue("description", req.description())
                .addValue("releasedAt", req.releasedAt() != null ? Timestamp.valueOf(req.releasedAt()) : null)
                .addValue("isCurrent", req.isCurrent() != null ? req.isCurrent() : false)
                .addValue("metadata", req.metadata() != null ? req.metadata() : "{}");
    }
}
