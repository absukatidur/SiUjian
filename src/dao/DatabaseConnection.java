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

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public synchronized Connection getConnection() {
        try {
            if (connection == null || connection.isClosed() || !connection.isValid(2)) {
                connection = DriverManager.getConnection(url, username, password);
            }
            return connection;
        } catch (SQLException e) {
            throw new DataAccessException("Tidak dapat terhubung ke database (" + url + "). "
                    + "Pastikan MySQL berjalan dan konfigurasi db.properties benar.", e);
        }
    }

    public synchronized void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
                // koneksi sudah tidak dipakai
            }
            connection = null;
        }
    }

    /** Bagian kode yang dijalankan di dalam transaksi. */
    @FunctionalInterface
    public interface SqlWork<R> {
        R run(Connection conn) throws SQLException;
    }

    /** Menjalankan beberapa query sebagai satu transaksi (commit / rollback). */
    public synchronized <R> R transaction(SqlWork<R> work) {
        Connection conn = getConnection();
        try {
            conn.setAutoCommit(false);
            R hasil = work.run(conn);
            conn.commit();
            return hasil;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // abaikan, error utama tetap dilempar
            }
            throw new DataAccessException("Transaksi database gagal: " + e.getMessage(), e);
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
                // abaikan
            }
        }
    }
}