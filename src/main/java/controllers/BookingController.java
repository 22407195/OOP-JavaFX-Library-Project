package controllers;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.scene.control.Alert;
import models.DataChangeListener;
import models.DataStore;
import models.GroupRoomBooking;
import models.InvalidBookingException;
import models.QuietPodBooking;
import models.RoomBooking;
import models.RoomBookingFactory;
import views.BookingTab;

/**
 * @author Yasin Hadavand
 */
public class BookingController implements DataChangeListener {

    private static final String FILE = "data/bookings.csv";
    private final BookingTab view;
    private final DataStore store = DataStore.getInstance();

    public BookingController(BookingTab view) {
        this.view = view;
        store.addListener(this);

        view.typeBox.setOnAction(e -> updateFields());
        view.addBtn.setOnAction(e -> addBooking());
        view.deleteBtn.setOnAction(e -> deleteBooking());
        view.saveBtn.setOnAction(e -> saveCsv(true));
        view.loadBtn.setOnAction(e -> loadCsv(true));
        view.calcSelectedBtn.setOnAction(e -> calcSelectedFee());

        updateFields();
        loadCsv(false);
    }

    @Override
    public void onDataChanged() {
        view.listView.getItems().setAll(store.getBookings());
        updateTotalFees();
    }

    private void updateFields() {
        String type = view.typeBox.getValue();
        boolean isPod = "POD".equals(type);
        boolean isGroup = "GROUP".equals(type);

        view.podBox.setVisible(isPod);
        view.podBox.setManaged(isPod);
        view.groupBox.setVisible(isGroup);
        view.groupBox.setManaged(isGroup);
    }

    private void addBooking() {
        String type = view.typeBox.getValue();
        if (type == null) {
            showError("Please select POD or GROUP first.");
            return;
        }

        try {
            String bookingId = view.bookingIdField.getText();
            String memberId = view.memberIdField.getText();
            LocalDate date = view.datePicker.getValue();
            int hours = Integer.parseInt(view.hoursField.getText().trim());
            double rate = Double.parseDouble(view.rateField.getText().trim());

            RoomBooking booking;
            if ("POD".equals(type)) {
                boolean needsMonitor = view.monitorBox.isSelected();
                booking = new QuietPodBooking(bookingId, memberId, date, hours, rate, needsMonitor);
            } else {
                int attendees = Integer.parseInt(view.attendeesField.getText().trim());
                boolean needsProjector = view.projectorBox.isSelected();
                booking =
                        new GroupRoomBooking(
                                bookingId, memberId, date, hours, rate, attendees, needsProjector);
            }

            store.addBooking(booking);
            saveCsv(false);
            clearForm();
        } catch (NumberFormatException ex) {
            showError("Please enter valid numbers for Hours, Hourly Rate, and Attendees.");
        } catch (InvalidBookingException ex) {
            showError(ex.getMessage());
        }
    }

    private void clearForm() {
        view.bookingIdField.clear();
        view.memberIdField.clear();
        view.datePicker.setValue(LocalDate.now());
        view.hoursField.clear();
        view.rateField.clear();
        view.monitorBox.setSelected(false);
        view.attendeesField.clear();
        view.projectorBox.setSelected(false);
    }

    private void deleteBooking() {
        RoomBooking selected = view.listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a booking to delete.");
            return;
        }
        store.removeBooking(selected);
        view.selectedFeeLabel.setText("Selected: $0.00");
        saveCsv(false);
    }

    private void calcSelectedFee() {
        RoomBooking selected = view.listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a booking from the list first.");
            return;
        }
        double fee = selected.calculateBookingFee();
        view.selectedFeeLabel.setText(
                String.format(Locale.US, "Selected (%s): $%.2f", selected.getBookingId(), fee));
    }

    private void updateTotalFees() {
        double total = 0.0;
        for (RoomBooking booking : store.getBookings()) {
            total += booking.calculateBookingFee();
        }
        view.totalFeeLabel.setText(String.format(Locale.US, "Total Fees: $%.2f", total));
    }

    public void saveQuietly() {
        saveCsv(false);
    }

    private void saveCsv(boolean showPopup) {
        File f = new File(FILE);
        File parent = f.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (PrintWriter out = new PrintWriter(new FileWriter(f))) {
            for (RoomBooking booking : store.getBookings()) {
                out.println(booking.toCsvRow());
            }
            if (showPopup) {
                showInfo(
                        "Saved "
                                + store.getBookings().size()
                                + " booking(s) to:\n"
                                + f.getAbsolutePath());
            }
        } catch (IOException ex) {
            showError("Save failed: " + ex.getMessage());
        }
    }

    private void loadCsv(boolean showMissingAlert) {
        File f = new File(FILE);
        if (!f.exists()) {
            if (showMissingAlert) {
                showError("File not found at:\n" + f.getAbsolutePath());
            }
            return;
        }

        List<RoomBooking> loaded = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    loaded.add(RoomBookingFactory.fromCsvRow(line));
                }
            }
            store.setBookings(loaded);
        } catch (IOException | InvalidBookingException ex) {
            showError("Load failed: " + ex.getMessage());
        }
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg);
        alert.showAndWait();
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg);
        alert.showAndWait();
    }
}
