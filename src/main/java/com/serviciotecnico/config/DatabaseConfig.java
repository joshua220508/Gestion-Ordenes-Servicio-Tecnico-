package com.serviciotecnico.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Lee config.properties del classpath y entrega conexiones JDBC. */
public final class DatabaseConfig {

    private DatabaseConfig() {
    }

    public static Connection getConnection() throws SQLException {
        Properties p = cargar();
        return DriverManager.getConnection(
                requerido(p, "db.url"), requerido(p, "db.user"), p.getProperty("db.password", ""));
    }

    private static Properties cargar() throws SQLException {
        try (InputStream in = DatabaseConfig.class.getResourceAsStream("/config.properties")) {
            if (in == null) {
                throw new SQLException("No se encontró config.properties. Copie "
                        + "src/main/resources/config.properties.example como config.properties.");
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                Properties p = new Properties();
                p.load(reader);
                return p;
            }
        } catch (IOException e) {
            throw new SQLException("No se pudo leer config.properties: " + e.getMessage(), e);
        }
    }

    private static String requerido(Properties p, String clave) throws SQLException {
        String valor = p.getProperty(clave);
        if (valor == null || valor.isBlank()) {
            throw new SQLException("Falta la propiedad '" + clave + "' en config.properties.");
        }
        return valor.trim();
    }
}
