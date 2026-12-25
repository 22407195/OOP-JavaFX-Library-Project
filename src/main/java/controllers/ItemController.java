package controllers;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.Alert;
import models.*;
import views.ItemTab;

/**
 * controller of the ItemTab
 *
 * @author Iliya Ahmadi Poorzadeh
 */
public class ItemController {

  private static final String FILE = "data/items.csv";
  private final ItemTab view;
  private final List<LibraryItem> items = new ArrayList<>();

  public ItemController(ItemTab view) {
    this.view = view;

    view.typeBox.setOnAction(e -> updateFields());
    view.addBtn.setOnAction(e -> addItem());
    view.deleteBtn.setOnAction(e -> deleteItem());
    view.feeBtn.setOnAction(e -> calcTotalFees());
    view.saveBtn.setOnAction(e -> saveCsv());
    view.loadBtn.setOnAction(e -> loadCsv(true));

    updateFields();
    loadCsv(false);
  }

  private void updateFields() {
    String type = view.typeBox.getValue();
    boolean isBook = "BOOK".equals(type);
    boolean isMag = "MAGAZINE".equals(type);

    view.bookBox.setVisible(isBook);
    view.bookBox.setManaged(isBook);
    view.magBox.setVisible(isMag);
    view.magBox.setManaged(isMag);
  }

  private void addItem() {
    String type = view.typeBox.getValue();
    if (type == null) {
      showAlert("Please select BOOK or MAGAZINE first.");
      return;
    }

    try {
      String id = view.idField.getText();
      String title = view.titleField.getText();
      double value = Double.parseDouble(view.valueField.getText().trim());
      int year = Integer.parseInt(view.yearField.getText().trim());

      LibraryItem item;
      if (type.equals("BOOK")) {
        item =
            new Book(
                id,
                title,
                value,
                year,
                view.authorField.getText(),
                view.isbnField.getText(),
                Integer.parseInt(view.pagesField.getText().trim()));
      } else {
        item =
            new Magazine(
                id,
                title,
                value,
                year,
                Integer.parseInt(view.issueField.getText().trim()),
                view.monthField.getText(),
                view.archivedBox.isSelected());
      }

      items.add(item);
      view.listView.getItems().setAll(items);
    } catch (NumberFormatException ex) {
      showAlert("Please enter valid numbers.");
    } catch (InvalidItemException ex) {
      showAlert(ex.getMessage());
    }
  }

  private void deleteItem() {
    LibraryItem selected = view.listView.getSelectionModel().getSelectedItem();
    if (selected != null) {
      items.remove(selected);
      view.listView.getItems().setAll(items);
    }
  }

  private void calcTotalFees() {
    try {
      int days = Integer.parseInt(view.daysLateField.getText().trim());
      double total = 0;
      for (LibraryItem item : items) {
        total += item.calculateLateFee(days);
      }
      view.totalLabel.setText(String.format("Total: $%.2f", total));
    } catch (Exception ex) {
      showAlert(ex.getMessage());
    }
  }

  private void saveCsv() {
    try (PrintWriter out = new PrintWriter(new FileWriter(FILE))) {
      for (LibraryItem item : items) {
        out.println(item.toCsvRow());
      }
      showAlert("Saved " + items.size() + " item(s) to:\n" + new File(FILE).getAbsolutePath());
    } catch (IOException ex) {
      showAlert("Save failed: " + ex.getMessage());
    }
  }

  private void loadCsv(boolean showMissingAlert) {
    File f = new File(FILE);
    if (!f.exists()) {
      if (showMissingAlert) {
        String msg = "File not found at:\n" + f.getAbsolutePath();
        showAlert(msg);
      }
      return;
    }

    items.clear();
    try (BufferedReader in = new BufferedReader(new FileReader(f))) {
      String line;
      while ((line = in.readLine()) != null) {
        if (!line.trim().isEmpty()) {
          items.add(LibraryItemFactory.fromCsvRow(line));
        }
      }
      view.listView.getItems().setAll(items);
    } catch (IOException | InvalidItemException ex) {
      showAlert("Load failed: " + ex.getMessage());
    }
  }

  private void showAlert(String msg) {
    Alert alert = new Alert(Alert.AlertType.INFORMATION, msg);
    alert.showAndWait();
  }
}
