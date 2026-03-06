package org.example.repository;

import org.example.model.Contact;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ContactRepository {

    @Value("${spring.datasource.name}")
    private String tableName;

    private final JdbcTemplate jdbcTemplate;

    public ContactRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Contact> findUnsent(int limit) {

        String sql = """
                SELECT id, first_name, email
                FROM %s
                WHERE sent = 0
                LIMIT ?
                """.formatted(tableName);

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) ->
                        new Contact(
                                rs.getInt("id"),
                                rs.getString("first_name"),
                                rs.getString("email")
                        ),
                limit
        );
    }

    public void markAsSent(int id) {

        String sql = "UPDATE %s SET sent = 1 WHERE id = ?".formatted(tableName);

        int rows = jdbcTemplate.update(sql, id);
    }
}