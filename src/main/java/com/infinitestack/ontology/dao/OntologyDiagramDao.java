package com.infinitestack.ontology.dao;

import com.infinitestack.ontology.dto.OntologyDiagramDto;
import com.infinitestack.ontology.dto.OntologyDiagramRequest;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class OntologyDiagramDao {

    private final NamedParameterJdbcTemplate jdbc;

    private static final String SELECT_COLS = """
            SELECT id, name, description, canvas_json::text AS canvas_json, created_at, updated_at
            FROM is_ontology.ontology_diagram
            """;

    private final RowMapper<OntologyDiagramDto> mapper = (rs, rn) -> new OntologyDiagramDto(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getString("canvas_json"),
            rs.getTimestamp("created_at").toLocalDateTime(),
            rs.getTimestamp("updated_at").toLocalDateTime()
    );

    public OntologyDiagramDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public OntologyDiagramDto insert(OntologyDiagramRequest req) {
        String sql = """
                INSERT INTO is_ontology.ontology_diagram (name, description, canvas_json, created_at, updated_at)
                VALUES (:name, :description, :canvasJson::jsonb, now(), now())
                RETURNING id
                """;
        var params = new MapSqlParameterSource()
                .addValue("name", req.name())
                .addValue("description", req.description())
                .addValue("canvasJson", req.canvasJson());
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder, new String[]{"id"});
        return findById((Long) keyHolder.getKey()).orElseThrow();
    }

    public Optional<OntologyDiagramDto> findById(Long id) {
        return jdbc.query(SELECT_COLS + "WHERE id = :id", Map.of("id", id), mapper)
                .stream().findFirst();
    }

    public List<OntologyDiagramDto> findAll() {
        return jdbc.query(SELECT_COLS + "ORDER BY updated_at DESC", Map.of(), mapper);
    }

    public OntologyDiagramDto update(Long id, OntologyDiagramRequest req) {
        String sql = """
                UPDATE is_ontology.ontology_diagram
                SET name = :name, description = :description, canvas_json = :canvasJson::jsonb, updated_at = now()
                WHERE id = :id
                """;
        var params = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("name", req.name())
                .addValue("description", req.description())
                .addValue("canvasJson", req.canvasJson());
        jdbc.update(sql, params);
        return findById(id).orElseThrow();
    }

    public void delete(Long id) {
        jdbc.update("DELETE FROM is_ontology.ontology_diagram WHERE id = :id", Map.of("id", id));
    }
}
