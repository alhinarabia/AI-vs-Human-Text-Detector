package com.detector.db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** SQLite storage (file detector.db is created automatically). */
public class HistoryDao {
    private static final String URL = "jdbc:sqlite:detector.db";

    public HistoryDao() {
        try (Connection c = DriverManager.getConnection(URL); Statement s = c.createStatement()) {
            s.execute("""
                CREATE TABLE IF NOT EXISTS history (
                  id INTEGER PRIMARY KEY AUTOINCREMENT,
                  text TEXT NOT NULL,
                  label TEXT NOT NULL,
                  prob_ai REAL NOT NULL,
                  created_at TEXT DEFAULT (datetime('now','localtime'))
                )""");
        } catch (SQLException e) { throw new RuntimeException("Database init failed", e); }
    }

    public void insert(String text, String label, double probAi) {
        String sql = "INSERT INTO history(text,label,prob_ai) VALUES(?,?,?)";
        try (Connection c = DriverManager.getConnection(URL); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, text); p.setString(2, label); p.setDouble(3, probAi);
            p.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<HistoryRecord> findAll() {
        List<HistoryRecord> list = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(URL); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM history ORDER BY id DESC")) {
            while (r.next())
                list.add(new HistoryRecord(r.getInt("id"), r.getString("created_at"),
                        r.getString("label"), r.getDouble("prob_ai"), r.getString("text")));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public void delete(int id) {
        try (Connection c = DriverManager.getConnection(URL);
             PreparedStatement p = c.prepareStatement("DELETE FROM history WHERE id=?")) {
            p.setInt(1, id); p.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void clear() {
        try (Connection c = DriverManager.getConnection(URL); Statement s = c.createStatement()) {
            s.executeUpdate("DELETE FROM history");
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
