package views;

import java.time.LocalDate;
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
    private Label total = new Label("Total Fee: 0.00");

    public BookingTab() {

        setText("Study Space Bookings");
        setClosable(false);

        TextField bookingId = new TextField();
        TextField memberId = new TextField();
        TextField hours = new TextField();
        TextField rate = new TextField();
        TextField attendees = new TextField();

        DatePicker date = new DatePicker(LocalDate.now());

        ComboBox<String> type = new ComboBox<>();
        type.getItems().addAll("Quiet Pod", "Group Room");
        type.setValue("Quiet Pod");

        CheckBox monitor = new CheckBox("Monitor");
        CheckBox projector = new CheckBox("Projector");

        Button add = new Button("Add");
        Button delete = new Button("Delete");

        GridPane form = new GridPane();

        form.setHgap(10);
        form.setVgap(10);

        form.addRow(0, new Label("Booking ID:"), bookingId);
        form.addRow(1, new Label("Member ID:"), memberId);
        form.addRow(2, new Label("Date:"), date);
        form.addRow(3, new Label("Hours:"), hours);
        form.addRow(4, new Label("Base Rate:"), rate);
        form.addRow(5, new Label("Type:"), type);
        form.addRow(6, new Label("Attendees:"), attendees);
        form.addRow(7, monitor, projector);

        list.setCellFactory(view -> new ListCell<RoomBooking>() {

            @Override
            protected void updateItem(RoomBooking booking, boolean empty) {
                super.updateItem(booking, empty);

                if (empty || booking == null) {
                    setText(null);
                } else {
                    setText(booking.getBookingId() + " | "
                            + booking.getMemberId() + " | "
                            + booking.getDate() + " | Fee: "
                            + booking.calculateBookingFee());
                }
            }
        });

        add.setOnAction(e -> {
            try {

                RoomBooking booking;

                int h = Integer.parseInt(hours.getText());
                double r = Double.parseDouble(rate.getText());

                if (type.getValue().equals("Quiet Pod")) {

                    booking = new QuietPodBooking(
                            bookingId.getText(), memberId.getText(),
                            date.getValue(), h, r, monitor.isSelected());

                } else {

                    booking = new GroupRoomBooking(
                            bookingId.getText(), memberId.getText(),
                            date.getValue(), h, r,
                            Integer.parseInt(attendees.getText()),
                            projector.isSelected());
                }

                for (RoomBooking b : list.getItems()) {
                    if (b.getBookingId().equals(booking.getBookingId())) {
                        throw new InvalidBookingException("Duplicate booking ID");
                    }
                }

                list.getItems().add(booking);
                updateTotal();

            } catch (NumberFormatException ex) {
                showError("Invalid numeric input");

            } catch (InvalidBookingException ex) {
                showError(ex.getMessage());
            }
        });

        delete.setOnAction(e -> {

            RoomBooking selected = list.getSelectionModel().getSelectedItem();

            if (selected != null) {
                list.getItems().remove(selected);
                updateTotal();
            } else {
                showError("Select a booking");
            }
        });

        VBox layout = new VBox(10, form,
                new HBox(10, add, delete), list, total);

        layout.setPadding(new Insets(10));

        setContent(layout);
    }

    private void updateTotal() {

        double sum = 0;

        for (RoomBooking booking : list.getItems()) {
            sum += booking.calculateBookingFee();
        }

        total.setText(String.format("Total Fee: %.2f", sum));
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(message);
        alert.showAndWait();
    }
}