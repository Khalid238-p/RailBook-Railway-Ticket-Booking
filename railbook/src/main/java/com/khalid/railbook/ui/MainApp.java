package com.khalid.railbook.ui;

import com.khalid.railbook.db.Database;
import com.khalid.railbook.model.Booking;
import com.khalid.railbook.model.Train;
import com.khalid.railbook.repository.BookingRepository;
import com.khalid.railbook.repository.TrainRepository;
import com.khalid.railbook.service.BookingService;
import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.function.Function;

/** JavaFX front end: search trains, book seats, view and cancel bookings. */
public class MainApp extends Application {
    private BookingService service;
    private final TableView<Train> trainTable = new TableView<>();
    private final TableView<Booking> bookingTable = new TableView<>();
    private final Label status = new Label("Ready");

    @Override
    public void start(Stage stage) {
        Database db = new Database("jdbc:sqlite:railbook.db");
        service = new BookingService(new TrainRepository(db), new BookingRepository(db));

        TextField from = new TextField();
        from.setPromptText("From");
        TextField to = new TextField();
        to.setPromptText("To");
        Button search = new Button("Search");
        search.setOnAction(e -> refreshTrains(from.getText(), to.getText()));

        TextField name = new TextField();
        name.setPromptText("Passenger name");
        Spinner<Integer> seats = new Spinner<>(1, BookingService.MAX_SEATS_PER_BOOKING, 1);
        Button book = new Button("Book selected train");
        book.setOnAction(e -> {
            Train t = trainTable.getSelectionModel().getSelectedItem();
            if (t == null) {
                status.setText("Select a train first");
                return;
            }
            try {
                Booking b = service.book(t.getId(), name.getText(), seats.getValue());
                status.setText("Booked. PNR " + b.getPnr());
                refreshTrains(from.getText(), to.getText());
                refreshBookings();
            } catch (RuntimeException ex) {
                status.setText("Error: " + ex.getMessage());
            }
        });

        Button cancel = new Button("Cancel selected booking");
        cancel.setOnAction(e -> {
            Booking b = bookingTable.getSelectionModel().getSelectedItem();
            if (b == null) {
                status.setText("Select a booking first");
                return;
            }
            try {
                service.cancel(b.getPnr());
                status.setText("Cancelled PNR " + b.getPnr());
                refreshTrains(from.getText(), to.getText());
                refreshBookings();
            } catch (RuntimeException ex) {
                status.setText("Error: " + ex.getMessage());
            }
        });

        trainTable.getColumns().addAll(java.util.List.of(
                text("No", Train::getNumber), text("Train", Train::getName),
                text("From", Train::getSource), text("To", Train::getDestination),
                text("Departs", Train::getDeparture), number("Seats left", Train::getAvailableSeats)));
        bookingTable.getColumns().addAll(java.util.List.of(
                text("PNR", Booking::getPnr), text("Passenger", Booking::getPassengerName),
                number("Seats", Booking::getSeats), text("Status", Booking::getStatus),
                text("Booked at", Booking::getBookedAt)));

        VBox root = new VBox(8,
                new HBox(8, from, to, search),
                trainTable,
                new HBox(8, name, seats, book),
                new Label("My bookings"),
                bookingTable,
                new HBox(8, cancel),
                status);
        root.setPadding(new Insets(12));

        refreshTrains("", "");
        refreshBookings();

        stage.setTitle("RailBook - Railway Ticket Booking");
        stage.setScene(new Scene(root, 820, 640));
        stage.show();
    }

    private void refreshTrains(String from, String to) {
        trainTable.setItems(FXCollections.observableArrayList(service.searchTrains(from, to)));
    }

    private void refreshBookings() {
        bookingTable.setItems(FXCollections.observableArrayList(service.allBookings()));
    }

    private static <T> TableColumn<T, String> text(String title, Function<T, String> getter) {
        TableColumn<T, String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new SimpleStringProperty(getter.apply(c.getValue())));
        return col;
    }

    private static <T> TableColumn<T, Number> number(String title, Function<T, Integer> getter) {
        TableColumn<T, Number> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new SimpleIntegerProperty(getter.apply(c.getValue())));
        return col;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
