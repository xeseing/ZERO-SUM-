package com.zerosum.db;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

// Phase 1: only checks the connection. Planned: save games in MySQL through a DAO.
public class DBConnection {

    public static final String DEFAULT_CONFIG = "config/db-config.txt";

    private static final String[] REQUIRED_KEYS = {"url", "user", "password"};
    // SQL state for "unable to connect", so callers can show a standard code.
    private static final String CANNOT_CONNECT = "08001";

    private final String configPath;

    public DBConnection(String configPath) {
        this.configPath = configPath;
    }

    // Opens one connection, reads the server and driver names from its metadata, and closes it again.
    public String describe() throws SQLException {
        try (Connection c = open()) {
            DatabaseMetaData meta = c.getMetaData();
            return "Connected: " + meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion()
                    + ", driver " + meta.getDriverName();
        }
    }

    // A new connection from the settings in the config file. The caller closes it.
    Connection open() throws SQLException {
        Map<String, String> settings = readAndCheck();
        return DriverManager.getConnection(
                settings.get("url"), settings.get("user"), settings.get("password"));
    }

    // Read on every check, so the user can fix the file and retry without restarting.
    private Map<String, String> readAndCheck() throws SQLException {
        Map<String, String> values;
        try {
            values = readConfig();
        } catch (IOException e) {
            throw new SQLException("Cannot read " + configPath + ": " + e.getMessage(), CANNOT_CONNECT);
        }
        for (String key : REQUIRED_KEYS) {
            if (!values.containsKey(key)) {
                throw new SQLException("Missing '" + key + "' in " + configPath, CANNOT_CONNECT);
            }
        }
        return values;
    }

    // key=value lines; blank lines and # comments are skipped. Limit 2 keeps any '=' inside the password.
    private Map<String, String> readConfig() throws IOException {
        Map<String, String> values = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(configPath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("=", 2);
                if (parts.length == 2) {
                    values.put(parts[0].trim(), parts[1].trim());
                }
            }
        }
        return values;
    }
}
