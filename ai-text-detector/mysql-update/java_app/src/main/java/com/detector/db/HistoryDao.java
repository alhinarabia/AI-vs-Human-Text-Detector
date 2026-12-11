package com.detector.db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** MySQL storage (XAMPP). Database and table are created automatically. */
public class HistoryDao {
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "ai_detector";
    private static final String URL = SERVER_URL + DB_NAME + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";   // XAMPP default is empty

    public HistoryDao() {
        try (Connection c = DriverManager.getConnection(SERVER_URL + "?useSSL=false&allowPublicKeyRetrieval=true", USER, PASSWORD);
             Statement s = c.createStatement()) {
            s.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
        } catch (SQLException e) {
            throw new RuntimeException("Cannot connect to MySQL. Start MySQL in the XAMPP Control Panel.\n" + e.getMessage(), e);
        }
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS history (
                  id INT AUTO_INCREMENT PRIMARY KEY,
                  text LONGTEXT NOT NULL,
                  label VARCHAR(10) NOT NULL,
                  prob_ai DOUBLE NOT NULL,
                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )""");
        } catch (SQLException e) { throw new RuntimeException("Table creation failed: " + e.getMessage(), e); }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public void insert(String text, String label, double probAi) {
        String sql = "INSERT INTO history(text,label,prob_ai) VALUES(?,?,?)";
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, text); p.setString(2, label); p.setDouble(3, probAi);
            p.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<HistoryRecord> findAll() {
        List<HistoryRecord> list = new ArrayList<>();
        String sql = "SELECT id, text, label, prob_ai, DATE_FORMAT(created_at,'%Y-%m-%d %H:%i') AS created_at FROM history ORDER BY id DESC";
        try (Connection c = connect(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next())
                list.add(new HistoryRecord(r.getInt("id"), r.getString("created_at"),
                        r.getString("label"), r.getDouble("prob_ai"), r.getString("text")));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public void delete(int id) {
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement("DELETE FROM history WHERE id=?")) {
            p.setInt(1, id); p.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void clear() {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.executeUpdate("DELETE FROM history");
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
