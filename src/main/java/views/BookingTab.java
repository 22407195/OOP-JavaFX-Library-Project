package views;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import controllers.BookingController;
import models.*;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;

/**
 * Study space booking interface.
 *
 * @author Yasin Hadavand
 */
public class BookingTab extends Tab {

    private ListView<RoomBooking> list = new ListView<>();
    private Label total = new Label("Total Fee: $0.00");
    private BookingController controller;

    public BookingTab() {

        setText("Study Space Bookings");
        setClosable(false);

        TextField bookingId = new TextField();
        bookingId.setPromptText("Booking ID (e.g. B001)");

        TextField memberId = new TextField();
        memberId.setPromptText("Member ID");

        TextField hours = new TextField();
        hours.setPromptText("Booking Hours");

        TextField rate = new TextField();
        rate.setPromptText("Base Rate ($)");

        TextField attendees = new TextField();
        attendees.setPromptText("Number of Attendees");

        DatePicker date = new DatePicker(LocalDate.now());
        date.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> type = new ComboBox<>();

        type.getItems().addAll("Quiet Pod", "Group Room");
        type.setValue("Quiet Pod");
        type.setMaxWidth(Double.MAX_VALUE);

        CheckBox monitor = new CheckBox("Monitor");
        CheckBox projector = new CheckBox("Projector");

        Button add = new Button("Add");
        Button delete = new Button("Delete");
        Button save = new Button("Save");
        Button load = new Button("Load");

        Button calculate = new Button("Calc Selected");
        Label selectedFee = new Label("Selected: $0.00");

        VBox groupOptions = new VBox(6, attendees, projector);

        groupOptions.setVisible(false);
        groupOptions.setManaged(false);

        type.setOnAction(e -> {

            boolean group = type.getValue().equals("Group Room");

            groupOptions.setVisible(group);
            groupOptions.setManaged(group);

            monitor.setVisible(!group);
            monitor.setManaged(!group);
        });

        VBox form = new VBox(6,
                type,
                bookingId,
                memberId,
                date,
                hours,
                rate,
                monitor,
                groupOptions,
                new HBox(6, add, delete),
                new HBox(6, save, load));

        form.setPrefWidth(230);
        form.setMinWidth(230);

        list.setCellFactory(view -> new ListCell<RoomBooking>() {

            @Override
            protected void updateItem(RoomBooking booking, boolean empty) {

                super.updateItem(booking, empty);

                if (empty || booking == null) {

                    setText(null);

                } else {

                    String bookingType =
                            booking instanceof QuietPodBooking
                            ? "Quiet Pod" : "Group Room";

                    setText(booking.getBookingId()
                            + " | Member: " + booking.getMemberId()
                            + " | " + bookingType
                            + " | " + booking.getDate()
                            + " | " + booking.getHours() + " hrs"
                            + " | Fee: "
                            + String.format(Locale.US, "$%.2f",
                                    booking.calculateBookingFee()));
                }
            }
        });

        add.setOnAction(e -> {
            try {

                int h = Integer.parseInt(hours.getText().trim());
                double r = Double.parseDouble(rate.getText().trim());

                RoomBooking booking;

                if (type.getValue().equals("Quiet Pod")) {

                    booking = new QuietPodBooking(
                            bookingId.getText(), memberId.getText(),
                            date.getValue(), h, r,
                            monitor.isSelected());

                } else {

                    booking = new GroupRoomBooking(
                            bookingId.getText(), memberId.getText(),
                            date.getValue(), h, r,
                            Integer.parseInt(attendees.getText().trim()),
                            projector.isSelected());
                }

                controller.registerBooking(booking);

            } catch (NumberFormatException ex) {

                showError("Invalid numeric input");

            } catch (InvalidBookingException ex) {

                showError(ex.getMessage());
            }
        });

        delete.setOnAction(e -> {

            RoomBooking selected =
                    list.getSelectionModel().getSelectedItem();

            if (selected != null) {
                controller.cancelBooking(selected);
                selectedFee.setText("Selected: $0.00");
            } else {
                showError("Select a booking");
            }
        });

        save.setOnAction(e -> controller.saveQuietly());

        load.setOnAction(e -> {
            controller.restoreBookings();
            selectedFee.setText("Selected: $0.00");
        });

        calculate.setOnAction(e -> {

            RoomBooking selected =
                    list.getSelectionModel().getSelectedItem();

            if (selected != null) {

                selectedFee.setText(String.format(
                        Locale.US, "Selected: $%.2f",
                        selected.calculateBookingFee()));

            } else {
                showError("Select a booking");
            }
        });

        HBox bottom = new HBox(12, calculate, selectedFee, total);

        VBox right = new VBox(8, list, bottom);

        VBox.setVgrow(list, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);

        HBox layout = new HBox(12, form, right);

        layout.setPadding(new Insets(10));

        setContent(layout);
    }

    private void updateTotal() {

        double sum = 0;

        for (RoomBooking booking : list.getItems()) {
            sum += booking.calculateBookingFee();
        }

        total.setText(
                String.format(Locale.US, "Total Fee: $%.2f", sum));
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void attachController(BookingController controller) {
        this.controller = controller;
    }

    public void refreshBookings(List<RoomBooking> bookings) {

        list.getItems().setAll(bookings);
        updateTotal();
    }
}