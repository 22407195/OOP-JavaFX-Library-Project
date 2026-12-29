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
import models.FacultyMember;
import models.InvalidMemberException;
import models.LibraryMember;
import models.LibraryMemberFactory;
import models.StudentMember;
import views.MemberTab;

/**
 * @author Najmeh Alsadat Hashemizadeh Haghighi
 */
public class MemberController implements DataChangeListener {

    private static final String FILE = "data/members.csv";
    private final MemberTab view;
    private final DataStore store = DataStore.getInstance();

    public MemberController(MemberTab view) {
        this.view = view;
        store.addListener(this);

        view.typeBox.setOnAction(e -> updateFields());
        view.addBtn.setOnAction(e -> addMember());
        view.deleteBtn.setOnAction(e -> deleteMember());
        view.saveBtn.setOnAction(e -> saveCsv(true));
        view.loadBtn.setOnAction(e -> loadCsv(true));
        view.calcSelectedBtn.setOnAction(e -> calcSelectedFee());

        updateFields();
        loadCsv(false);
    }

    @Override
    public void onDataChanged() {
        view.listView.getItems().setAll(store.getMembers());
        updateTotalFees();
    }

    private void updateFields() {
        String type = view.typeBox.getValue();
        boolean isStudent = "STUDENT".equals(type);
        boolean isFaculty = "FACULTY".equals(type);

        view.studentBox.setVisible(isStudent);
        view.studentBox.setManaged(isStudent);
        view.facultyBox.setVisible(isFaculty);
        view.facultyBox.setManaged(isFaculty);
    }

    private void addMember() {
        String type = view.typeBox.getValue();
        if (type == null) {
            showError("Please select STUDENT or FACULTY first.");
            return;
        }

        try {
            String id = view.idField.getText();
            String name = view.nameField.getText();
            String email = view.emailField.getText();
            int joinYear = Integer.parseInt(view.joinYearField.getText().trim());
            double baseFee = Double.parseDouble(view.baseFeeField.getText().trim());

            LibraryMember member;
            if (type.equals("STUDENT")) {
                int credits = Integer.parseInt(view.creditsField.getText().trim());
                boolean scholarship = view.scholarshipBox.isSelected();
                member = new StudentMember(id, name, email, joinYear, baseFee, credits, scholarship);
            } else {
                String dept = view.departmentField.getText();
                boolean tenured = view.tenuredBox.isSelected();
                member = new FacultyMember(id, name, email, joinYear, baseFee, dept, tenured);
            }

            store.addMember(member);
            saveCsv(false);
            clearForm();
        } catch (NumberFormatException ex) {
            showError("Please enter valid numbers for Join Year, Base Fee, and Credits.");
        } catch (InvalidMemberException ex) {
            showError(ex.getMessage());
        }
    }

    private void clearForm() {
        view.idField.clear();
        view.nameField.clear();
        view.emailField.clear();
        view.joinYearField.clear();
        view.baseFeeField.clear();
        view.creditsField.clear();
        view.scholarshipBox.setSelected(false);
        view.departmentField.clear();
        view.tenuredBox.setSelected(false);
    }

    private void deleteMember() {
        LibraryMember selected = view.listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a member to delete.");
            return;
        }
        store.removeMember(selected);
        view.selectedFeeLabel.setText("Selected: $0.00");
        saveCsv(false);
    }

    private void calcSelectedFee() {
        LibraryMember selected = view.listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a member from the list first.");
            return;
        }
        double fee = selected.calculateAnnualFee();
        view.selectedFeeLabel.setText(
                String.format(Locale.US, "Selected (%s): $%.2f", selected.getMemberId(), fee));
    }

    private void updateTotalFees() {
        double total = 0.0;
        for (LibraryMember member : store.getMembers()) {
            total += member.calculateAnnualFee();
        }
        view.totalFeeLabel.setText(String.format(Locale.US, "Total Annual Fees: $%.2f", total));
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
            for (LibraryMember member : store.getMembers()) {
                out.println(member.toCsvRow());
            }
            if (showPopup) {
                showInfo("Saved " + store.getMembers().size() + " member(s) to:\n" + f.getAbsolutePath());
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

        List<LibraryMember> loaded = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    loaded.add(LibraryMemberFactory.fromCsvRow(line));
                }
            }
            store.setMembers(loaded);
        } catch (IOException | InvalidMemberException ex) {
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
