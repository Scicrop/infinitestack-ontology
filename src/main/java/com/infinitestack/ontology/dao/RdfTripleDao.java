package com.infinitestack.ontology.dao;

import com.infinitestack.ontology.dto.RdfTripleDto;
import com.infinitestack.ontology.dto.RdfTripleRequest;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class RdfTripleDao {

    private final NamedParameterJdbcTemplate jdbc;

    private static final String SELECT_COLS = """
            SELECT id, subject_uri, predicate_uri, object_uri, object_literal,
                   datatype_uri, lang, metadata::text AS metadata
            FROM is_ontology.rdf_triple
            """;

    private final RowMapper<RdfTripleDto> mapper = (rs, rn) -> new RdfTripleDto(
            rs.getLong("id"),
            rs.getString("subject_uri"),
            rs.getString("predicate_uri"),
            rs.getString("object_uri"),
            rs.getString("object_literal"),
            rs.getString("datatype_uri"),
            rs.getString("lang"),
            rs.getString("metadata")
    );

    public RdfTripleDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public RdfTripleDto insert(RdfTripleRequest req) {
        String sql = """
                INSERT INTO is_ontology.rdf_triple
                    (subject_uri, predicate_uri, object_uri, object_literal, datatype_uri, lang, metadata)
                VALUES
                    (:subjectUri, :predicateUri, :objectUri, :objectLiteral, :datatypeUri, :lang, :metadata::jsonb)
                RETURNING id
                """;
        var params = toParams(req);
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder, new String[]{"id"});
        return findById((Long) keyHolder.getKey()).orElseThrow();
    }

    public Optional<RdfTripleDto> findById(Long id) {
        return jdbc.query(SELECT_COLS + "WHERE id = :id", Map.of("id", id), mapper).stream().findFirst();
    }

    public List<RdfTripleDto> findBySubjectUri(String subjectUri) {
        return jdbc.query(SELECT_COLS + "WHERE subject_uri = :uri", Map.of("uri", subjectUri), mapper);
    }

    public List<RdfTripleDto> findByPredicateUri(String predicateUri) {
        return jdbc.query(SELECT_COLS + "WHERE predicate_uri = :uri", Map.of("uri", predicateUri), mapper);
    }

    public List<RdfTripleDto> search(String subject, String predicate, String object) {
        var params = new MapSqlParameterSource();
        var where = new StringBuilder(" WHERE 1=1");
        if (subject != null && !subject.isBlank()) {
            where.append(" AND subject_uri ILIKE :subject");
            params.addValue("subject", "%" + subject + "%");
        }
        if (predicate != null && !predicate.isBlank()) {
            where.append(" AND predicate_uri ILIKE :predicate");
            params.addValue("predicate", "%" + predicate + "%");
        }
        if (object != null && !object.isBlank()) {
            where.append(" AND (object_uri ILIKE :object OR object_literal ILIKE :object)");
            params.addValue("object", "%" + object + "%");
        }
        return jdbc.query(SELECT_COLS + where, params, mapper);
    }

    public void delete(Long id) {
        jdbc.update("DELETE FROM is_ontology.rdf_triple WHERE id = :id", Map.of("id", id));
    }

    private MapSqlParameterSource toParams(RdfTripleRequest req) {
        return new MapSqlParameterSource()
                .addValue("subjectUri", req.subjectUri())
                .addValue("predicateUri", req.predicateUri())
                .addValue("objectUri", req.objectUri())
                .addValue("objectLiteral", req.objectLiteral())
                .addValue("datatypeUri", req.datatypeUri())
                .addValue("lang", req.lang())
                .addValue("metadata", req.metadata() != null ? req.metadata() : "{}");
    }
}
