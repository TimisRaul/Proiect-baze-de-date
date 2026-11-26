package com.asigurari.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {

    private static final Properties FILE_PROPS = loadProperties();

    private static final String URL = readConfig(
            "db.url", "DB_URL", "jdbc:postgresql://localhost:5432/asigurari");
    private static final String USER = readConfig(
            "db.user", "DB_USER", "postgres");
    private static final String PASSWORD = readConfig(
            "db.password", "DB_PASSWORD", "");

    private DatabaseConnection() {
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        Path localFile = Path.of("db.properties");
        if (Files.exists(localFile)) {
            try (InputStream in = Files.newInputStream(localFile)) {
                props.load(in);
                return props;
            } catch (IOException ignored) {
            }
        }
        try (InputStream in = DatabaseConnection.class.getResourceAsStream("/db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException ignored) {
        }
        return props;
    }

    private static String readConfig(String propKey, String envKey, String defaultValue) {
        String fromFile = FILE_PROPS.getProperty(propKey);
        if (fromFile != null && !fromFile.isBlank()) {
            return fromFile.trim();
        }
        String fromSysProp = System.getProperty(envKey);
        if (fromSysProp != null && !fromSysProp.isBlank()) {
            return fromSysProp.trim();
        }
        String fromEnv = System.getenv(envKey);
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv.trim();
        }
        return defaultValue;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}