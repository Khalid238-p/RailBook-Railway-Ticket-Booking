package com.khalid.railbook.repository;

import com.khalid.railbook.db.Database;
import com.khalid.railbook.model.Booking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** JDBC access to the bookings table. */
public class BookingRepository {
    private static final String COLUMNS = "pnr, train_id, passenger_name, seats, status, booked_at";

    private final Database db;

    public BookingRepository(Database db) {
        this.db = db;
    }

    public void save(Booking b) {
        try (Connection c = db.connect();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO bookings(" + COLUMNS + ") VALUES (?,?,?,?,?,?)")) {
            ps.setString(1, b.getPnr());
            ps.setInt(2, b.getTrainId());
            ps.setString(3, b.getPassengerName());
            ps.setInt(4, b.getSeats());
            ps.setString(5, b.getStatus());
            ps.setString(6, b.getBookedAt());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save booking", e);
        }
    }

    public Optional<Booking> findByPnr(String pnr) {
        List<Booking> result = query("SELECT " + COLUMNS + " FROM bookings WHERE pnr = ?", pnr);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    public List<Booking> findAll() {
        return query("SELECT " + COLUMNS + " FROM bookings ORDER BY booked_at DESC");
    }

    public void updateStatus(String pnr, String status) {
        try (Connection c = db.connect();
             PreparedStatement ps = c.prepareStatement("UPDATE bookings SET status = ? WHERE pnr = ?")) {
            ps.setString(1, status);
            ps.setString(2, pnr);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not update booking", e);
        }
    }

    private List<Booking> query(String sql, Object... params) {
        List<Booking> list = new ArrayList<>();
        try (Connection c = db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Booking(rs.getString("pnr"), rs.getInt("train_id"),
                            rs.getString("passenger_name"), rs.getInt("seats"),
                            rs.getString("status"), rs.getString("booked_at")));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read bookings", e);
        }
        return list;
    }
}
