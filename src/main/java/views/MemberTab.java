package views;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import models.LibraryMember;

/**
 * @author Najmeh Alsadat Hashemizadeh Haghighi
 */
public class MemberTab extends Tab {

    public ComboBox<String> typeBox = new ComboBox<>();
    public TextField idField = new TextField();
    public TextField nameField = new TextField();
    public TextField emailField = new TextField();
    public TextField joinYearField = new TextField();
    public TextField baseFeeField = new TextField();

    public TextField creditsField = new TextField();
    public CheckBox scholarshipBox = new CheckBox("Has Scholarship");
    public VBox studentBox = new VBox(6, creditsField, scholarshipBox);

    public TextField departmentField = new TextField();
    public CheckBox tenuredBox = new CheckBox("Tenured");
    public VBox facultyBox = new VBox(6, departmentField, tenuredBox);

    public Button addBtn = new Button("Add");
    public Button deleteBtn = new Button("Delete");
    public Button saveBtn = new Button("Save");
    public Button loadBtn = new Button("Load");
    public Button calcSelectedBtn = new Button("Calc Selected Fee");

    public Label selectedFeeLabel = new Label("Selected: $0.00");
    public Label totalFeeLabel = new Label("Total Annual Fees: $0.00");

    public ListView<LibraryMember> listView = new ListView<>();

    public MemberTab() {
        super("Members");
        setClosable(false);

        typeBox.getItems().addAll("STUDENT", "FACULTY");
        typeBox.setPromptText("Select Member Type");
        typeBox.setMaxWidth(Double.MAX_VALUE);

        idField.setPromptText("Member ID (e.g. M005)");
        nameField.setPromptText("Full Name");
        emailField.setPromptText("Email");
        joinYearField.setPromptText("Join Year (e.g. 2025)");
        baseFeeField.setPromptText("Base Annual Fee ($)");

        creditsField.setPromptText("Credits (1-30)");
        departmentField.setPromptText("Department");

        studentBox.setVisible(false);
        studentBox.setManaged(false);
        facultyBox.setVisible(false);
        facultyBox.setManaged(false);

        VBox form =
                new VBox(
                        6,
                        typeBox,
                        idField,
                        nameField,
                        emailField,
                        joinYearField,
                        baseFeeField,
                        studentBox,
                        facultyBox,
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
