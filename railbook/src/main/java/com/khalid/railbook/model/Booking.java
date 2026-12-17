package com.khalid.railbook.model;

/** A passenger booking identified by a PNR. */
public class Booking {
    public static final String CONFIRMED = "CONFIRMED";
    public static final String CANCELLED = "CANCELLED";

    private final String pnr;
    private final int trainId;
    private final String passengerName;
    private final int seats;
    private final String status;
    private final String bookedAt;

    public Booking(String pnr, int trainId, String passengerName, int seats,
                   String status, String bookedAt) {
        this.pnr = pnr;
        this.trainId = trainId;
        this.passengerName = passengerName;
        this.seats = seats;
        this.status = status;
        this.bookedAt = bookedAt;
    }

    public String getPnr() { return pnr; }
    public int getTrainId() { return trainId; }
    public String getPassengerName() { return passengerName; }
    public int getSeats() { return seats; }
    public String getStatus() { return status; }
    public String getBookedAt() { return bookedAt; }
}
