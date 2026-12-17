package com.khalid.railbook.service;

import com.khalid.railbook.model.Booking;
import com.khalid.railbook.model.Train;
import com.khalid.railbook.repository.BookingRepository;
import com.khalid.railbook.repository.TrainRepository;
import com.khalid.railbook.util.PnrGenerator;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Unit tests: repositories are mocked with Mockito, the static PnrGenerator with PowerMock. */
@RunWith(PowerMockRunner.class)
@PrepareForTest(PnrGenerator.class)
public class BookingServiceTest {
    private TrainRepository trains;
    private BookingRepository bookings;
    private BookingService service;

    private final Train train = new Train(1, "11005", "Dadar Chalukya Express",
            "Belagavi", "Mumbai", "18:35", 100, 10);

    @Before
    public void setUp() {
        trains = Mockito.mock(TrainRepository.class);
        bookings = Mockito.mock(BookingRepository.class);
        service = new BookingService(trains, bookings);
        PowerMockito.mockStatic(PnrGenerator.class);
        PowerMockito.when(PnrGenerator.next()).thenReturn("1234567890");
    }

    @Test
    public void bookConfirmsTicketAndReducesSeats() {
        when(trains.findById(1)).thenReturn(Optional.of(train));

        Booking result = service.book(1, "  Khalid ", 3);

        assertEquals("1234567890", result.getPnr());
        assertEquals("Khalid", result.getPassengerName());
        assertEquals(Booking.CONFIRMED, result.getStatus());
        verify(trains).updateAvailableSeats(1, 7);
        ArgumentCaptor<Booking> saved = ArgumentCaptor.forClass(Booking.class);
        verify(bookings).save(saved.capture());
        assertEquals(3, saved.getValue().getSeats());
    }

    @Test(expected = IllegalStateException.class)
    public void bookFailsWhenNotEnoughSeats() {
        Train almostFull = new Train(1, "11005", "Dadar Chalukya Express",
                "Belagavi", "Mumbai", "18:35", 100, 2);
        when(trains.findById(1)).thenReturn(Optional.of(almostFull));

        service.book(1, "Khalid", 3);
    }

    @Test(expected = IllegalArgumentException.class)
    public void bookRejectsBlankName() {
        service.book(1, "   ", 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void bookRejectsInvalidSeatCount() {
        service.book(1, "Khalid", 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void bookRejectsUnknownTrain() {
        when(trains.findById(99)).thenReturn(Optional.empty());
        service.book(99, "Khalid", 1);
    }

    @Test
    public void cancelRestoresSeatsAndMarksCancelled() {
        Booking existing = new Booking("1234567890", 1, "Khalid", 2, Booking.CONFIRMED, "2026-01-01T10:00");
        when(bookings.findByPnr("1234567890")).thenReturn(Optional.of(existing));
        when(trains.findById(1)).thenReturn(Optional.of(train));

        service.cancel("1234567890");

        verify(trains).updateAvailableSeats(1, 12);
        verify(bookings).updateStatus("1234567890", Booking.CANCELLED);
    }

    @Test(expected = IllegalStateException.class)
    public void cancelTwiceIsRejected() {
        Booking cancelled = new Booking("1234567890", 1, "Khalid", 2, Booking.CANCELLED, "2026-01-01T10:00");
        when(bookings.findByPnr("1234567890")).thenReturn(Optional.of(cancelled));
        try {
            service.cancel("1234567890");
        } finally {
            verify(trains, never()).updateAvailableSeats(Mockito.anyInt(), Mockito.anyInt());
            verify(bookings, never()).updateStatus(any(), any());
        }
    }
}
