package com.khalid.railbook.model;

/** A train with a fixed route and a seat inventory. */
public class Train {
    private final int id;
    private final String number;
    private final String name;
    private final String source;
    private final String destination;
    private final String departure;
    private final int totalSeats;
    private final int availableSeats;

    public Train(int id, String number, String name, String source, String destination,
                 String departure, int totalSeats, int availableSeats) {
        this.id = id;
        this.number = number;
        this.name = name;
        this.source = source;
        this.destination = destination;
        this.departure = departure;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
    }

    public int getId() { return id; }
    public String getNumber() { return number; }
    public String getName() { return name; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public String getDeparture() { return departure; }
    public int getTotalSeats() { return totalSeats; }
    public int getAvailableSeats() { return availableSeats; }
}
