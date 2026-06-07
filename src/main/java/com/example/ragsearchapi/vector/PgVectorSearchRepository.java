package com.example.ragsearchapi.vector;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PgVectorSearchRepository {

    private final JdbcTemplate jdbcTemplate;

    public PgVectorSearchRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<SearchResultRow> searchSimilar(String queryVector, int topK) {
        return jdbcTemplate.query("""
                        SELECT
                            file_name,
                            source_path,
                            chunk_index,
                            snippet_text,
                            embedding <=> ?::vector AS distance
                        FROM embedded_chunks
                        ORDER BY embedding <=> ?::vector
                        LIMIT ?
                        """,
                (rs, rowNum) -> new SearchResultRow(
                        rs.getString("file_name"),
                        rs.getString("source_path"),
                        rs.getInt("chunk_index"),
                        rs.getString("snippet_text"),
                        rs.getDouble("distance")
                ),
                queryVector,
                queryVector,
                topK
        );
    }
}