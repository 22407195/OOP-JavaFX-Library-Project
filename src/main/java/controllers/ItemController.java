package controllers;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.Alert;
import models.*;
import views.ItemTab;

/**
 * @author Iliya Ahmadi Poorzadeh
 */
public class ItemController implements DataChangeListener {

  private static final String FILE = "data/items.csv";
  private final ItemTab view;
  private final DataStore store = DataStore.getInstance();

  public ItemController(ItemTab view) {
    this.view = view;
    store.addListener(this);

    view.typeBox.setOnAction(e -> updateFields());
    view.addBtn.setOnAction(e -> addItem());
    view.deleteBtn.setOnAction(e -> deleteItem());
    view.feeBtn.setOnAction(e -> calcTotalFees());
    view.saveBtn.setOnAction(e -> saveCsv(true));
    view.loadBtn.setOnAction(e -> loadCsv(true));
    view.totalLateFeeBtn.setOnAction(e -> calcAllTotalFees());

    updateFields();
    loadCsv(false);
  }

  @Override
  public void onDataChanged() {
    view.listView.getItems().setAll(store.getItems());
    updateTotalLateFeesQuietly();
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
      showError("Please select BOOK or MAGAZINE first.");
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

      store.addItem(item);
      saveCsv(false);
      clearForm();
    } catch (NumberFormatException ex) {
      showError("Please enter valid numbers.");
    } catch (InvalidItemException ex) {
      showError(ex.getMessage());
    }
  }

  private void clearForm() {
    view.idField.clear();
    view.titleField.clear();
    view.valueField.clear();
    view.yearField.clear();
    view.authorField.clear();
    view.isbnField.clear();
    view.pagesField.clear();
    view.issueField.clear();
    view.monthField.clear();
    view.archivedBox.setSelected(false);
  }

  private void deleteItem() {
    LibraryItem selected = view.listView.getSelectionModel().getSelectedItem();
    if (selected == null) {
      showError("Please select an item to delete.");
      return;
    }
    store.removeItem(selected);
    view.totalLabel.setText("Total: $0.00");
    saveCsv(false);
  }

  private void calcTotalFees() {
    LibraryItem selected = view.listView.getSelectionModel().getSelectedItem();
    if (selected == null) {
      showError("Please select an item from the list first.");
      return;
    }

    try {
      int days = Integer.parseInt(view.daysLateField.getText().trim());
      double fee = selected.calculateLateFee(days);
      view.totalLabel.setText(String.format("%s: $%.2f", selected.getItemId(), fee));
    } catch (NumberFormatException ex) {
      showError("Days late must be a whole number.");
    } catch (InvalidItemException ex) {
      showError(ex.getMessage());
    }
  }

  public void calcAllTotalFees() {
    double total = 0.0;
    try {
      int days = Integer.parseInt(view.daysLateField.getText().trim());
      for (LibraryItem item : store.getItems()) {
        total += item.calculateLateFee(days);
      }
      view.totalAllLabel.setText(String.format("Total Late Fees: $%.2f", total));

    } catch (NumberFormatException ex) {
      showError("Days late must be a whole number.");
    } catch (InvalidItemException e) {
      showError(e.getMessage());
    }
  }

  private void updateTotalLateFeesQuietly() {
    try {
      int days = Integer.parseInt(view.daysLateField.getText().trim());
      double total = 0.0;
      for (LibraryItem item : store.getItems()) {
        total += item.calculateLateFee(days);
      }
      view.totalAllLabel.setText(String.format("Total Late Fees: $%.2f", total));
    } catch (NumberFormatException | InvalidItemException ignored) {
    }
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
      for (LibraryItem item : store.getItems()) {
        out.println(item.toCsvRow());
      }
      if (showPopup) {
        showInfo("Saved " + store.getItems().size() + " item(s) to:\n" + f.getAbsolutePath());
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

    List<LibraryItem> loaded = new ArrayList<>();
    try (BufferedReader in = new BufferedReader(new FileReader(f))) {
      String line;
      while ((line = in.readLine()) != null) {
        if (!line.trim().isEmpty()) {
          loaded.add(LibraryItemFactory.fromCsvRow(line));
        }
      }
      store.setItems(loaded);
    } catch (IOException | InvalidItemException ex) {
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
