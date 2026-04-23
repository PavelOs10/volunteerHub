package com.volunteerhub.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/** Единая точка доступа к БД через пул HikariCP. */
public final class DatabaseManager {

    private static final Logger log = LoggerFactory.getLogger(DatabaseManager.class);
    private static HikariDataSource dataSource;

    private DatabaseManager() {}

    /** Инициализация пула при старте приложения. Вызывается из AppListener. */
    public static synchronized void init() {
        if (dataSource != null) return;

        Properties props = new Properties();
        try (InputStream in = DatabaseManager.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (in == null) throw new IllegalStateException("db.properties не найден в classpath");
            props.load(in);
        } catch (Exception e) {
            throw new RuntimeException("Не удалось загрузить db.properties", e);
        }

        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(props.getProperty("db.url"));
        cfg.setUsername(props.getProperty("db.user"));
        cfg.setPassword(props.getProperty("db.password"));
        cfg.setDriverClassName(props.getProperty("db.driver"));
        cfg.setMaximumPoolSize(Integer.parseInt(props.getProperty("db.pool.maxSize", "10")));
        cfg.setMinimumIdle(Integer.parseInt(props.getProperty("db.pool.minIdle", "2")));
        cfg.setConnectionTimeout(Long.parseLong(props.getProperty("db.pool.connectionTimeout", "30000")));
        cfg.setPoolName("VolunteerHubPool");

        dataSource = new HikariDataSource(cfg);
        log.info("HikariCP инициализирован: {}", cfg.getJdbcUrl());
    }

    public static Connection getConnection() throws SQLException {
        if (dataSource == null) init();
        return dataSource.getConnection();
    }

    public static void shutdown() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
            log.info("HikariCP закрыт");
        }
    }
}
