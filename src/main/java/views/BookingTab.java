package views;

import java.time.LocalDate;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import models.RoomBooking;

/**
 * @author Yasin Hadavand
 */
public class BookingTab extends Tab {

    public ComboBox<String> typeBox = new ComboBox<>();
    public TextField bookingIdField = new TextField();
    public TextField memberIdField = new TextField();
    public DatePicker datePicker = new DatePicker(LocalDate.now());
    public TextField hoursField = new TextField();
    public TextField rateField = new TextField();

    public CheckBox monitorBox = new CheckBox("Needs Monitor");
    public VBox podBox = new VBox(6, monitorBox);

    public TextField attendeesField = new TextField();
    public CheckBox projectorBox = new CheckBox("Needs Projector");
    public VBox groupBox = new VBox(6, attendeesField, projectorBox);

    public Button addBtn = new Button("Add");
    public Button deleteBtn = new Button("Delete");
    public Button saveBtn = new Button("Save");
    public Button loadBtn = new Button("Load");
    public Button calcSelectedBtn = new Button("Calc Selected");

    public Label selectedFeeLabel = new Label("Selected: $0.00");
    public Label totalFeeLabel = new Label("Total Fees: $0.00");

    public ListView<RoomBooking> listView = new ListView<>();

    public BookingTab() {
        super("Bookings");
        setClosable(false);

        typeBox.getItems().addAll("POD", "GROUP");
        typeBox.setPromptText("Select Booking Type");
        typeBox.setMaxWidth(Double.MAX_VALUE);

        bookingIdField.setPromptText("Booking ID (e.g. B001)");
        memberIdField.setPromptText("Member ID (e.g. M001)");
        datePicker.setMaxWidth(Double.MAX_VALUE);
        hoursField.setPromptText("Booking Hours");
        rateField.setPromptText("Base Hourly Rate ($)");
        attendeesField.setPromptText("Attendees (min 2)");

        podBox.setVisible(false);
        podBox.setManaged(false);
        groupBox.setVisible(false);
        groupBox.setManaged(false);

        VBox form =
                new VBox(
                        6,
                        typeBox,
                        bookingIdField,
                        memberIdField,
                        datePicker,
                        hoursField,
                        rateField,
                        podBox,
                        groupBox,
                        new HBox(6, addBtn, deleteBtn),
                        new HBox(6, saveBtn, loadBtn));
        form.setPrefWidth(230);

        HBox bottom = new HBox(12, calcSelectedBtn, selectedFeeLabel, totalFeeLabel);
        VBox.setVgrow(listView, Priority.ALWAYS);
        VBox right = new VBox(8, listView, bottom);
        HBox.setHgrow(right, Priority.ALWAYS);

        HBox root = new HBox(12, form, right);
        root.setPadding(new Insets(10));
        setContent(root);
    }
}
