package com.infinitestack.ontology.dao;

import com.infinitestack.ontology.dto.OntologySchemaDto;
import com.infinitestack.ontology.dto.OntologySchemaRequest;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class OntologySchemaDao {

    private final NamedParameterJdbcTemplate jdbc;

    private static final String SELECT_COLS = """
            SELECT id, code, label, description, metadata::text AS metadata
            FROM is_ontology.ontology_schema
            """;

    private final RowMapper<OntologySchemaDto> mapper = (rs, rn) -> new OntologySchemaDto(
            rs.getLong("id"),
            rs.getString("code"),
            rs.getString("label"),
            rs.getString("description"),
            rs.getString("metadata")
    );

    public OntologySchemaDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public OntologySchemaDto insert(OntologySchemaRequest req) {
        String sql = """
                INSERT INTO is_ontology.ontology_schema (code, label, description, metadata)
                VALUES (:code, :label, :description, :metadata::jsonb)
                RETURNING id
                """;
        var params = toParams(req);
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder, new String[]{"id"});
        return findById((Long) keyHolder.getKey()).orElseThrow();
    }

    public List<OntologySchemaDto> findAll() {
        return jdbc.query(SELECT_COLS + "ORDER BY label", Map.of(), mapper);
    }

    public Optional<OntologySchemaDto> findById(Long id) {
        return jdbc.query(SELECT_COLS + "WHERE id = :id", Map.of("id", id), mapper).stream().findFirst();
    }

    public Optional<OntologySchemaDto> findByCode(String code) {
        return jdbc.query(SELECT_COLS + "WHERE code = :code", Map.of("code", code), mapper).stream().findFirst();
    }

    public OntologySchemaDto update(Long id, OntologySchemaRequest req) {
        String sql = """
                UPDATE is_ontology.ontology_schema SET
                    code = :code, label = :label, description = :description, metadata = :metadata::jsonb
                WHERE id = :id
                """;
        jdbc.update(sql, toParams(req).addValue("id", id));
        return findById(id).orElseThrow();
    }

    public void delete(Long id) {
        jdbc.update("DELETE FROM is_ontology.ontology_schema WHERE id = :id", Map.of("id", id));
    }

    private MapSqlParameterSource toParams(OntologySchemaRequest req) {
        return new MapSqlParameterSource()
                .addValue("code", req.code())
                .addValue("label", req.label())
                .addValue("description", req.description())
                .addValue("metadata", req.metadata() != null ? req.metadata() : "{}");
    }
}
