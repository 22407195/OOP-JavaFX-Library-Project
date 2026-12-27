package views;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import models.Staff;

/**
 * JavaFX Tab for Staff members.
 *
 * @author Parsa Roustaei
 */
public class StaffTab extends Tab {

    public ComboBox<String> typeBox = new ComboBox<>();
    public TextField idField = new TextField();
    public TextField nameField = new TextField();
    public TextField baseRateField = new TextField();
    public ComboBox<String> shiftBox = new ComboBox<>();

    public TextField certAllowanceField = new TextField();
    public TextField sectionsField = new TextField();
    public VBox librarianBox = new VBox(6, certAllowanceField, sectionsField);

    public TextField hoursWorkedField = new TextField();
    public TextField weekendShiftsField = new TextField();
    public VBox assistantBox = new VBox(6, hoursWorkedField, weekendShiftsField);

    public Button addBtn = new Button("Add");
    public Button deleteBtn = new Button("Delete");
    public Button calcSelectedBtn = new Button("Calc Selected");
    public Button calcTotalBtn = new Button("Calc Total");
    public Button saveBtn = new Button("Save");
    public Button loadBtn = new Button("Load");

    public Label selectedSalaryLabel = new Label("Selected: $0.00");
    public Label totalSalaryLabel = new Label("Total Salaries: $0.00");

    public ListView<Staff> listView = new ListView<>();

    public StaffTab() {
        super("Staff");
        setClosable(false);

        typeBox.getItems().addAll("LIBRARIAN", "ASSISTANT");
        typeBox.setPromptText("Select Staff Type");
        typeBox.setMaxWidth(Double.MAX_VALUE);

        shiftBox.getItems().addAll("MORNING", "EVENING", "NIGHT");
        shiftBox.setPromptText("Select Shift");
        shiftBox.setMaxWidth(Double.MAX_VALUE);

        idField.setPromptText("ID (e.g. S001)");
        nameField.setPromptText("Full Name");
        baseRateField.setPromptText("Base Rate (Salary / Hourly)");
        certAllowanceField.setPromptText("Cert Allowance ($)");
        sectionsField.setPromptText("Sections Managed");
        hoursWorkedField.setPromptText("Hours Worked");
        weekendShiftsField.setPromptText("Weekend Shifts");

        librarianBox.setVisible(false);
        librarianBox.setManaged(false);
        assistantBox.setVisible(false);
        assistantBox.setManaged(false);

        VBox form =
                new VBox(
                        6,
                        typeBox,
                        idField,
                        nameField,
                        baseRateField,
                        shiftBox,
                        librarianBox,
                        assistantBox,
                        new HBox(6, addBtn, deleteBtn),
                        new HBox(6, saveBtn, loadBtn));
        form.setPrefWidth(220);

        VBox buttons = new VBox(6, calcSelectedBtn, calcTotalBtn);
        VBox labels = new VBox(6, selectedSalaryLabel, totalSalaryLabel);
        HBox bottom = new HBox(12, buttons, labels);

        VBox right = new VBox(8, listView, bottom);
        right.setPrefWidth(550);

        HBox root = new HBox(12, form, right);
        root.setPadding(new Insets(10));
        setContent(root);
    }
}