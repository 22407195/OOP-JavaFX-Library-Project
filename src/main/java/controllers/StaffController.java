package controllers;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.scene.control.Alert;
import models.DataChangeListener;
import models.DataStore;
import models.InvalidStaffException;
import models.Librarian;
import models.LibraryAssistant;
import models.Staff;
import models.StaffFactory;
import views.StaffTab;

/**
 * @author Parsa Roustaei
 */
public class StaffController implements DataChangeListener {

    private static final String FILE = "data/staff.csv";
    private final StaffTab view;
    private final DataStore store = DataStore.getInstance();

    public StaffController(StaffTab view) {
        this.view = view;
        store.addListener(this);

        view.typeBox.setOnAction(e -> updateFields());
        view.addBtn.setOnAction(e -> addStaff());
        view.deleteBtn.setOnAction(e -> deleteStaff());
        view.calcSelectedBtn.setOnAction(e -> calcSelectedSalary());
        view.calcTotalBtn.setOnAction(e -> calcTotalSalaries());
        view.saveBtn.setOnAction(e -> saveCsv(true));
        view.loadBtn.setOnAction(e -> loadCsv(true));

        updateFields();
        loadCsv(false);
    }

    @Override
    public void onDataChanged() {
        view.listView.getItems().setAll(store.getStaff());
        calcTotalSalaries();
    }

    private void updateFields() {
        String type = view.typeBox.getValue();
        boolean isLibrarian = "LIBRARIAN".equals(type);
        boolean isAssistant = "ASSISTANT".equals(type);

        view.librarianBox.setVisible(isLibrarian);
        view.librarianBox.setManaged(isLibrarian);
        view.assistantBox.setVisible(isAssistant);
        view.assistantBox.setManaged(isAssistant);
    }

    private void addStaff() {
        String type = view.typeBox.getValue();
        if (type == null) {
            showError("Please select LIBRARIAN or ASSISTANT first.");
            return;
        }

        String shift = view.shiftBox.getValue();
        if (shift == null) {
            showError("Please select a shift first.");
            return;
        }

        try {
            String id = view.idField.getText();
            String name = view.nameField.getText();
            double baseRate = Double.parseDouble(view.baseRateField.getText().trim());

            Staff staff;
            if ("LIBRARIAN".equals(type)) {
                double certAllowance = Double.parseDouble(view.certAllowanceField.getText().trim());
                int sections = Integer.parseInt(view.sectionsField.getText().trim());
                staff = new Librarian(id, name, baseRate, shift, certAllowance, sections);
            } else {
                double hours = Double.parseDouble(view.hoursWorkedField.getText().trim());
                int weekendShifts = Integer.parseInt(view.weekendShiftsField.getText().trim());
                staff = new LibraryAssistant(id, name, baseRate, shift, hours, weekendShifts);
            }

            store.addStaff(staff);
            saveCsv(false);
            clearForm();
        } catch (NumberFormatException ex) {
            showError("Please enter valid numbers.");
        } catch (InvalidStaffException ex) {
            showError(ex.getMessage());
        }
    }

    private void clearForm() {
        view.idField.clear();
        view.nameField.clear();
        view.baseRateField.clear();
        view.certAllowanceField.clear();
        view.sectionsField.clear();
        view.hoursWorkedField.clear();
        view.weekendShiftsField.clear();
    }

    private void deleteStaff() {
        Staff selected = view.listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a staff member to delete.");
            return;
        }
        store.removeStaff(selected);
        view.selectedSalaryLabel.setText("Selected: $0.00");
        saveCsv(false);
    }

    private void calcSelectedSalary() {
        Staff selected = view.listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a staff member from the list first.");
            return;
        }
        double salary = selected.calculateMonthlySalary();
        view.selectedSalaryLabel.setText(
                String.format(Locale.US, "%s: $%.2f", selected.getStaffId(), salary));
    }

    private void calcTotalSalaries() {
        double total = 0.0;
        for (Staff staff : store.getStaff()) {
            total += staff.calculateMonthlySalary();
        }
        view.totalSalaryLabel.setText(String.format(Locale.US, "Total Salaries: $%.2f", total));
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
            for (Staff staff : store.getStaff()) {
                out.println(staff.toCsvRow());
            }
            if (showPopup) {
                showInfo(
                        "Saved "
                                + store.getStaff().size()
                                + " staff record(s) to:\n"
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

        List<Staff> loaded = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    loaded.add(StaffFactory.fromCsvRow(line));
                }
            }
            store.setStaff(loaded);
        } catch (IOException | InvalidStaffException ex) {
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
