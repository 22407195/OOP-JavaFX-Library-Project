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
import models.InvalidStaffException;
import models.Librarian;
import models.LibraryAssistant;
import models.Staff;
import models.StaffFactory;
import views.StaffTab;

/**
 * Controller for the StaffTab.
 *
 * @author Parsa Roustaei
 */
public class StaffController {

    private static final String FILE = "data/staff.csv";
    private final StaffTab view;
    private final List<Staff> staffList = new ArrayList<>();

    public StaffController(StaffTab view) {
        this.view = view;

        view.typeBox.setOnAction(e -> updateFields());
        view.addBtn.setOnAction(e -> addStaff());
        view.deleteBtn.setOnAction(e -> deleteStaff());
        view.calcSelectedBtn.setOnAction(e -> calcSelectedSalary());
        view.calcTotalBtn.setOnAction(e -> calcTotalSalaries());
        view.saveBtn.setOnAction(e -> saveCsv());
        view.loadBtn.setOnAction(e -> loadCsv(true));

        updateFields();
        loadCsv(false);
    }

    private void refreshList() {
        view.listView.getItems().setAll(staffList);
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

            for (Staff existing : staffList) {
                if (existing.getStaffId().equalsIgnoreCase(staff.getStaffId())) {
                    throw new InvalidStaffException("Duplicate Staff ID: " + staff.getStaffId());
                }
            }

            staffList.add(staff);
            refreshList();
        } catch (NumberFormatException ex) {
            showError("Please enter valid numbers.");
        } catch (InvalidStaffException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteStaff() {
        Staff selected = view.listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a staff member to delete.");
            return;
        }
        staffList.remove(selected);
        view.selectedSalaryLabel.setText("Selected: $0.00");
        refreshList();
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
        for (Staff staff : staffList) {
            total += staff.calculateMonthlySalary();
        }
        view.totalSalaryLabel.setText(String.format(Locale.US, "Total Salaries: $%.2f", total));
    }

    private void saveCsv() {
        File f = new File(FILE);
        File parent = f.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (PrintWriter out = new PrintWriter(new FileWriter(f))) {
            for (Staff staff : staffList) {
                out.println(staff.toCsvRow());
            }
            showInfo("Saved " + staffList.size() + " staff record(s) to:\n" + f.getAbsolutePath());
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
                    Staff staff = StaffFactory.fromCsvRow(line);
                    for (Staff existing : loaded) {
                        if (existing.getStaffId().equalsIgnoreCase(staff.getStaffId())) {
                            throw new InvalidStaffException(
                                    "Duplicate Staff ID in file: " + staff.getStaffId());
                        }
                    }
                    loaded.add(staff);
                }
            }
            staffList.clear();
            staffList.addAll(loaded);
            refreshList();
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