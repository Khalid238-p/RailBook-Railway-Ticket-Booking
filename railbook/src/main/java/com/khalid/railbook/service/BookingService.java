package com.khalid.railbook.service;

import com.khalid.railbook.model.Booking;
import com.khalid.railbook.model.Train;
import com.khalid.railbook.repository.BookingRepository;
import com.khalid.railbook.repository.TrainRepository;
import com.khalid.railbook.util.PnrGenerator;

import java.time.LocalDateTime;
import java.util.List;

/** Business rules for searching, booking and cancelling tickets. */
public class BookingService {
    public static final int MAX_SEATS_PER_BOOKING = 6;

    private final TrainRepository trains;
    private final BookingRepository bookings;

    public BookingService(TrainRepository trains, BookingRepository bookings) {
        this.trains = trains;
        this.bookings = bookings;
    }

    public List<Train> searchTrains(String source, String destination) {
        return trains.search(source, destination);
    }

    public List<Booking> allBookings() {
        return bookings.findAll();
    }

    public Booking book(int trainId, String passengerName, int seats) {
        if (passengerName == null || passengerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Passenger name is required");
        }
        if (seats < 1 || seats > MAX_SEATS_PER_BOOKING) {
            throw new IllegalArgumentException("Seats must be between 1 and " + MAX_SEATS_PER_BOOKING);
        }
        Train train = trains.findById(trainId)
                .orElseThrow(() -> new IllegalArgumentException("Train not found: " + trainId));
        if (train.getAvailableSeats() < seats) {
            throw new IllegalStateException("Only " + train.getAvailableSeats() + " seats left");
        }

        Booking booking = new Booking(PnrGenerator.next(), trainId, passengerName.trim(), seats,
                Booking.CONFIRMED, LocalDateTime.now().toString());
        trains.updateAvailableSeats(trainId, train.getAvailableSeats() - seats);
        bookings.save(booking);
        return booking;
    }

    public void cancel(String pnr) {
        Booking booking = bookings.findByPnr(pnr)
                .orElseThrow(() -> new IllegalArgumentException("PNR not found: " + pnr));
        if (Booking.CANCELLED.equals(booking.getStatus())) {
            throw new IllegalStateException("Booking already cancelled");
        }
        Train train = trains.findById(booking.getTrainId())
                .orElseThrow(() -> new IllegalStateException("Train missing for booking " + pnr));
        trains.updateAvailableSeats(train.getId(), train.getAvailableSeats() + booking.getSeats());
        bookings.updateStatus(pnr, Booking.CANCELLED);
    }
}
