package com.observability.backend.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.net.URI;
import java.net.URISyntaxException;

@Configuration
public class DataSourceConfig {

    @Bean
    public DataSource dataSource() {
        String dbUrl = System.getProperty("DB_URL");
        if (dbUrl == null || dbUrl.isEmpty()) {
            dbUrl = System.getenv("DB_URL");
        }
        if (dbUrl == null || dbUrl.isEmpty()) {
            dbUrl = System.getProperty("DATABASE_URL");
            if (dbUrl == null || dbUrl.isEmpty()) {
                dbUrl = System.getenv("DATABASE_URL");
            }
        }

        if (dbUrl == null || dbUrl.isEmpty()) {
            throw new IllegalArgumentException("❌ Database URL is not configured. Please set DB_URL or DATABASE_URL in environment.");
        }

        try {
            String cleanUrl = dbUrl.startsWith("jdbc:") ? dbUrl.substring(5) : dbUrl;
            URI uri = new URI(cleanUrl);
            
            String userInfo = uri.getUserInfo();
            String username = "";
            String password = "";
            if (userInfo != null && userInfo.contains(":")) {
                String[] parts = userInfo.split(":", 2);
                username = parts[0];
                password = parts[1];
            }

            String host = uri.getHost();
            int port = uri.getPort();
            if (port == -1) {
                port = 5432;
            }
            String path = uri.getPath();
            String query = uri.getQuery();

            String jdbcUrl = "jdbc:postgresql://" + host + ":" + port + path;
            if (query != null && !query.isEmpty()) {
                jdbcUrl += "?" + query;
            } else {
                jdbcUrl += "?sslmode=require";
            }

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(jdbcUrl);
            config.setUsername(username);
            config.setPassword(password);
            config.setDriverClassName("org.postgresql.Driver");
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);
            config.setIdleTimeout(30000);
            config.setConnectionTimeout(10000);
            
            return new HikariDataSource(config);

        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("❌ Invalid database URL format: " + dbUrl, e);
        }
    }
}
