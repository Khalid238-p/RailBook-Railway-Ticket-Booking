package com.khalid.railbook.repository;

import com.khalid.railbook.db.Database;
import com.khalid.railbook.model.Train;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** JDBC access to the trains table. */
public class TrainRepository {
    private static final String COLUMNS =
            "id, number, name, source, destination, departure, total_seats, available_seats";

    private final Database db;

    public TrainRepository(Database db) {
        this.db = db;
    }

    public List<Train> findAll() {
        return query("SELECT " + COLUMNS + " FROM trains ORDER BY departure");
    }

    /** Case-insensitive partial match on source and destination; blank means "any". */
    public List<Train> search(String source, String destination) {
        return query("SELECT " + COLUMNS + " FROM trains "
                        + "WHERE LOWER(source) LIKE ? AND LOWER(destination) LIKE ? ORDER BY departure",
                like(source), like(destination));
    }

    public Optional<Train> findById(int id) {
        List<Train> result = query("SELECT " + COLUMNS + " FROM trains WHERE id = ?", id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    public void updateAvailableSeats(int trainId, int availableSeats) {
        try (Connection c = db.connect();
             PreparedStatement ps = c.prepareStatement("UPDATE trains SET available_seats = ? WHERE id = ?")) {
            ps.setInt(1, availableSeats);
            ps.setInt(2, trainId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not update seats", e);
        }
    }

    private static String like(String value) {
        String v = value == null ? "" : value.trim().toLowerCase();
        return "%" + v + "%";
    }

    private List<Train> query(String sql, Object... params) {
        List<Train> trains = new ArrayList<>();
        try (Connection c = db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    trains.add(new Train(rs.getInt("id"), rs.getString("number"), rs.getString("name"),
                            rs.getString("source"), rs.getString("destination"), rs.getString("departure"),
                            rs.getInt("total_seats"), rs.getInt("available_seats")));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read trains", e);
        }
        return trains;
    }
}
