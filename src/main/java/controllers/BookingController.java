package controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javafx.scene.control.Alert;
import models.*;
import views.BookingTab;

/**
 * Manages study room reservations and file storage.
 *
 * @author Yasin Hadavand
 */
public class BookingController implements DataChangeListener {

    private final DataStore store = DataStore.getInstance();
    private final BookingTab view;

    private final Path bookingFile = Path.of("data/bookings.csv");
    private boolean storageReady = true;

    public BookingController(BookingTab view) {

        this.view = view;

        view.attachController(this);
        store.addListener(this);

        restoreBookings();
        onDataChanged();
    }

    public void registerBooking(RoomBooking booking)
            throws InvalidBookingException {

        if (!storageReady) {
            throw new InvalidBookingException("Booking storage is unavailable");
        }

        store.addBooking(booking);
        saveQuietly();
    }

    public void cancelBooking(RoomBooking booking) {

        if (!storageReady) {
            showError("Booking storage is unavailable");
            return;
        }

        store.removeBooking(booking);
        saveQuietly();
    }

    @Override
    public void onDataChanged() {

        view.refreshBookings(store.getBookings());
    }

    public void saveQuietly() {

        if (!storageReady) {
            return;
        }

        try {

            Files.createDirectories(bookingFile.getParent());

            List<String> rows = new ArrayList<>();

            for (RoomBooking booking : store.getBookings()) {
                rows.add(booking.toCsvRow());
            }

            Files.write(bookingFile, rows);

        } catch (IOException e) {

            showError("Cannot save bookings: " + e.getMessage());
        }
    }

    public void restoreBookings() {

        if (!Files.exists(bookingFile)) {
            return;
        }

        try {

            List<RoomBooking> restored = new ArrayList<>();

            for (String line : Files.readAllLines(bookingFile)) {

                if (!line.isBlank()) {
                    restored.add(parseBooking(line));
                }
            }

            store.setBookings(restored);
            storageReady = true;

        } catch (IOException | InvalidBookingException
                | IllegalArgumentException | DateTimeParseException e) {

            storageReady = false;
            showError("Cannot load bookings: " + e.getMessage());
        }
    }

    private RoomBooking parseBooking(String line)
            throws InvalidBookingException {

        String[] parts = line.split(";", -1);

        if (parts[0].equals("POD") && parts.length == 7) {

            return new QuietPodBooking(
                    parts[1],
                    parts[2],
                    LocalDate.parse(parts[3]),
                    Integer.parseInt(parts[4]),
                    Double.parseDouble(parts[5]),
                    readBoolean(parts[6]));
        }

        if (parts[0].equals("GROUP") && parts.length == 8) {

            return new GroupRoomBooking(
                    parts[1],
                    parts[2],
                    LocalDate.parse(parts[3]),
                    Integer.parseInt(parts[4]),
                    Double.parseDouble(parts[5]),
                    Integer.parseInt(parts[6]),
                    readBoolean(parts[7]));
        }

        throw new InvalidBookingException("Invalid booking CSV row");
    }

    private boolean readBoolean(String value)
            throws InvalidBookingException {

        if (!value.equalsIgnoreCase("true")
                && !value.equalsIgnoreCase("false")) {

            throw new InvalidBookingException("Invalid boolean value");
        }

        return Boolean.parseBoolean(value);
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(message);
        alert.showAndWait();
    }
}