package views;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import models.LibraryItem;

/**
 * JavaFX Tab for LibraryItems
 *
 * @author Iliya Ahmadi Poorzadeh
 */
public class ItemTab extends Tab {

  public ComboBox<String> typeBox = new ComboBox<>();
  public TextField idField = new TextField();
  public TextField titleField = new TextField();
  public TextField valueField = new TextField();
  public TextField yearField = new TextField();

  public TextField authorField = new TextField();
  public TextField isbnField = new TextField();
  public TextField pagesField = new TextField();
  public VBox bookBox = new VBox(6, authorField, isbnField, pagesField);

  public TextField issueField = new TextField();
  public TextField monthField = new TextField();
  public CheckBox archivedBox = new CheckBox("Archived");
  public VBox magBox = new VBox(6, issueField, monthField, archivedBox);

  public Button addBtn = new Button("Add");
  public Button deleteBtn = new Button("Delete");
  public Button feeBtn = new Button("Calc Late Fee");
  public Button totalLateFeeBtn = new Button("Calc Total Late");
  public Button saveBtn = new Button("Save");
  public Button loadBtn = new Button("Load");
  public TextField daysLateField = new TextField("5");
  public Label totalLabel = new Label("Total: $0.00");
  public Label totalAllLable = new Label("Total Late All: $0.00");

  public ListView<LibraryItem> listView = new ListView<>();

  public ItemTab() {
    super("Items");
    setClosable(false);

    typeBox.getItems().addAll("BOOK", "MAGAZINE");
    typeBox.setPromptText("Select Type");
    typeBox.setMaxWidth(Double.MAX_VALUE);

    idField.setPromptText("ID (e.g. B1)");
    titleField.setPromptText("Title");
    valueField.setPromptText("Base Value");
    yearField.setPromptText("Year");
    authorField.setPromptText("Author");
    isbnField.setPromptText("ISBN (10 or 13 digits)");
    pagesField.setPromptText("Pages");
    issueField.setPromptText("Issue #");
    monthField.setPromptText("Month (e.g. January)");
    daysLateField.setPrefWidth(50);

    bookBox.setVisible(false);
    bookBox.setManaged(false);
    magBox.setVisible(false);
    magBox.setManaged(false);

    VBox form =
        new VBox(
            6,
            typeBox,
            idField,
            titleField,
            valueField,
            yearField,
            bookBox,
            magBox,
            new HBox(6, addBtn, deleteBtn),
            new HBox(6, saveBtn, loadBtn));
    form.setPrefWidth(220);

    HBox bottom = new HBox(8, new Label("Days Late:"), daysLateField, new VBox(feeBtn,totalLateFeeBtn), new VBox(totalLabel,totalAllLable));
    VBox right = new VBox(8, listView, bottom);
    right.setPrefWidth(550);

    HBox root = new HBox(12, form, right);
    root.setPadding(new Insets(10));
    setContent(root);
  }
}
