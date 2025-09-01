package com.security.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Component
public class DatabaseHealthIndicator implements HealthIndicator {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public Health health() {
        try (Connection connection = dataSource.getConnection()) {
            // Test database connection
            if (connection.isValid(5)) {
                // Test a simple query
                String result = jdbcTemplate.queryForObject("SELECT 1", String.class);
                
                if ("1".equals(result)) {
                    return Health.up()
                        .withDetail("database", "MySQL")
                        .withDetail("status", "Database connection is healthy")
                        .withDetail("connection.valid", true)
                        .withDetail("query.test", "PASSED")
                        .build();
                } else {
                    return Health.down()
                        .withDetail("database", "MySQL")
                        .withDetail("error", "Database query test failed")
                        .withDetail("connection.valid", true)
                        .withDetail("query.test", "FAILED")
                        .build();
                }
            } else {
                return Health.down()
                    .withDetail("database", "MySQL")
                    .withDetail("error", "Database connection is not valid")
                    .withDetail("connection.valid", false)
                    .build();
            }
        } catch (SQLException e) {
            return Health.down()
                .withDetail("database", "MySQL")
                .withDetail("error", "Database connection failed: " + e.getMessage())
                .withDetail("sql.state", e.getSQLState())
                .withDetail("sql.error.code", e.getErrorCode())
                .build();
        } catch (Exception e) {
            return Health.down()
                .withDetail("database", "MySQL")
                .withDetail("error", "Database health check failed: " + e.getMessage())
                .build();
        }
    }
}
