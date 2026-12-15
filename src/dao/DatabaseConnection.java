package dao;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import exception.DataAccessException;

/**
 * Singleton pengelola koneksi database.
 * Konfigurasi dibaca dari file db.properties di folder kerja aplikasi;
 * jika file tidak ada, dipakai nilai default di bawah.
 */
public final class DatabaseConnection {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/siujian";
    private static final String DEFAULT_USERNAME = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static DatabaseConnection instance;

    private final String url;
    private final String username;
    private final String password;
    private Connection connection;

    private DatabaseConnection() {
        Properties p = new Properties();
        Path file = Path.of("db.properties");
        if (Files.exists(file)) {
            try (InputStream in = new FileInputStream(file.toFile())) {
                p.load(in);
            } catch (IOException e) {
                System.err.println("Gagal membaca db.properties: " + e.getMessage());
            }
        }
        url = p.getProperty("db.url", DEFAULT_URL);
        username = p.getProperty("db.username", DEFAULT_USERNAME);
        password = p.getProperty("db.password", DEFAULT_PASSWORD);
    }
}