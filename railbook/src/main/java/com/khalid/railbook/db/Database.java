package com.khalid.railbook.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Creates the SQLite schema and seeds sample trains on first run. */
public class Database {
    private final String url;

    public Database(String url) {
        this.url = url;
        init();
    }

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    private void init() {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS trains ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "number TEXT NOT NULL UNIQUE,"
                    + "name TEXT NOT NULL,"
                    + "source TEXT NOT NULL,"
                    + "destination TEXT NOT NULL,"
                    + "departure TEXT NOT NULL,"
                    + "total_seats INTEGER NOT NULL,"
                    + "available_seats INTEGER NOT NULL)");
            s.execute("CREATE TABLE IF NOT EXISTS bookings ("
                    + "pnr TEXT PRIMARY KEY,"
                    + "train_id INTEGER NOT NULL REFERENCES trains(id),"
                    + "passenger_name TEXT NOT NULL,"
                    + "seats INTEGER NOT NULL,"
                    + "status TEXT NOT NULL,"
                    + "booked_at TEXT NOT NULL)");
            try (ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM trains")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    seed(s);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not initialise database", e);
        }
    }

    private void seed(Statement s) throws SQLException {
        s.execute("INSERT INTO trains(number,name,source,destination,departure,total_seats,available_seats) VALUES"
                + "('12627','Karnataka Express','Bengaluru','New Delhi','19:20',120,120),"
                + "('11005','Dadar Chalukya Express','Belagavi','Mumbai','18:35',100,100),"
                + "('11023','Sahyadri Express','Belagavi','Pune','21:10',90,90),"
                + "('12163','Dadar Chennai Express','Mumbai','Chennai','21:05',110,110),"
                + "('12951','Mumbai Rajdhani','Mumbai','New Delhi','16:55',80,80)");
    }
}
