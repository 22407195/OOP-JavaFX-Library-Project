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
import models.DigitalResource;

/**
 * @author Sepeher Eydi Dalir
 */
public class DigitalResourceTab extends Tab {

    public ComboBox<String> typeBox = new ComboBox<>();
    public TextField idField = new TextField();
    public TextField titleField = new TextField();
    public TextField vendorField = new TextField();
    public TextField seatCountField = new TextField();

    public TextField pricePerSeatField = new TextField();
    public CheckBox newLicenseBox = new CheckBox("New License");
    public TextField drmFeeField = new TextField();
    public VBox ebookBox = new VBox(6, pricePerSeatField, newLicenseBox, drmFeeField);

    public TextField baseTierFeeField = new TextField();
    public TextField includedCapField = new TextField();
    public TextField overageRateField = new TextField();
    public TextField contractYearsField = new TextField();
    public VBox databaseBox =
            new VBox(6, baseTierFeeField, includedCapField, overageRateField, contractYearsField);

    public Button addBtn = new Button("Add");
    public Button deleteBtn = new Button("Delete");
    public Button saveBtn = new Button("Save");
    public Button loadBtn = new Button("Load");
    public Button calcSelectedBtn = new Button("Calc Selected Cost");

    public Label selectedCostLabel = new Label("Selected: $0.00");
    public Label totalCostLabel = new Label("Total Annual Cost: $0.00");

    public ListView<DigitalResource> listView = new ListView<>();

    public DigitalResourceTab() {
        super("E-Resources");
        setClosable(false);

        typeBox.getItems().addAll("EBOOK", "DATABASE");
        typeBox.setPromptText("Select Resource Type");
        typeBox.setMaxWidth(Double.MAX_VALUE);

        idField.setPromptText("Resource ID (e.g. R001)");
        titleField.setPromptText("Title");
        vendorField.setPromptText("Vendor");
        seatCountField.setPromptText("Seat Count");

        pricePerSeatField.setPromptText("Price Per Seat ($)");
        drmFeeField.setPromptText("DRM Setup Fee ($)");

        baseTierFeeField.setPromptText("Base Tier Fee ($)");
        includedCapField.setPromptText("Included Seat Cap");
        overageRateField.setPromptText("Overage Rate ($/seat)");
        contractYearsField.setPromptText("Contract Years (1-10)");

        ebookBox.setVisible(false);
        ebookBox.setManaged(false);
        databaseBox.setVisible(false);
        databaseBox.setManaged(false);

        VBox form =
                new VBox(
                        6,
                        typeBox,
                        idField,
                        titleField,
                        vendorField,
                        seatCountField,
                        ebookBox,
                        databaseBox,
                        new HBox(6, addBtn, deleteBtn),
                        new HBox(6, saveBtn, loadBtn));
        form.setPrefWidth(230);

        HBox bottom = new HBox(12, calcSelectedBtn, selectedCostLabel, totalCostLabel);
        VBox.setVgrow(listView, Priority.ALWAYS);
        VBox right = new VBox(8, listView, bottom);
        HBox.setHgrow(right, Priority.ALWAYS);

        HBox root = new HBox(12, form, right);
        root.setPadding(new Insets(10));
        setContent(root);
    }
}
