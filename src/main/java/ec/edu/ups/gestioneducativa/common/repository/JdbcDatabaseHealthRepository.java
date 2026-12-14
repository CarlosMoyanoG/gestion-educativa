package ec.edu.ups.gestioneducativa.common.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcDatabaseHealthRepository implements DatabaseHealthRepository {
    private final JdbcTemplate jdbcTemplate;
    public JdbcDatabaseHealthRepository(JdbcTemplate jdbcTemplate) { this.jdbcTemplate = jdbcTemplate; }
    @Override public boolean isDatabaseConnected() { return Boolean.TRUE.equals(jdbcTemplate.queryForObject("SELECT true", Boolean.class)); }
}

