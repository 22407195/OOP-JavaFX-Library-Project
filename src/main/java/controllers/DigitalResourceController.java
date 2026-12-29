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
import models.DatabaseSubscription;
import models.DigitalResource;
import models.DigitalResourceFactory;
import models.EBookLicense;
import models.InvalidResourceException;
import views.DigitalResourceTab;

/**
 * @author Sepeher Eydi Dalir
 */
public class DigitalResourceController implements DataChangeListener {

    private static final String FILE = "data/eresources.csv";
    private final DigitalResourceTab view;
    private final DataStore store = DataStore.getInstance();

    public DigitalResourceController(DigitalResourceTab view) {
        this.view = view;
        store.addListener(this);

        view.typeBox.setOnAction(e -> updateFields());
        view.addBtn.setOnAction(e -> addResource());
        view.deleteBtn.setOnAction(e -> deleteResource());
        view.saveBtn.setOnAction(e -> saveCsv(true));
        view.loadBtn.setOnAction(e -> loadCsv(true));
        view.calcSelectedBtn.setOnAction(e -> calcSelectedCost());

        updateFields();
        loadCsv(false);
    }

    @Override
    public void onDataChanged() {
        view.listView.getItems().setAll(store.getResources());
        updateTotalCosts();
    }

    private void updateFields() {
        String type = view.typeBox.getValue();
        boolean isEBook = "EBOOK".equals(type);
        boolean isDatabase = "DATABASE".equals(type);

        view.ebookBox.setVisible(isEBook);
        view.ebookBox.setManaged(isEBook);
        view.databaseBox.setVisible(isDatabase);
        view.databaseBox.setManaged(isDatabase);
    }

    private void addResource() {
        String type = view.typeBox.getValue();
        if (type == null) {
            showError("Please select EBOOK or DATABASE first.");
            return;
        }

        try {
            String id = view.idField.getText();
            String title = view.titleField.getText();
            String vendor = view.vendorField.getText();
            int seatCount = Integer.parseInt(view.seatCountField.getText().trim());

            DigitalResource resource;
            if (type.equals("EBOOK")) {
                double pricePerSeat = Double.parseDouble(view.pricePerSeatField.getText().trim());
                boolean isNewLicense = view.newLicenseBox.isSelected();
                double drmFee = Double.parseDouble(view.drmFeeField.getText().trim());
                resource =
                        new EBookLicense(
                                id, title, vendor, seatCount, pricePerSeat, isNewLicense, drmFee);
            } else {
                double baseTierFee = Double.parseDouble(view.baseTierFeeField.getText().trim());
                int includedCap = Integer.parseInt(view.includedCapField.getText().trim());
                double overageRate = Double.parseDouble(view.overageRateField.getText().trim());
                int contractYears = Integer.parseInt(view.contractYearsField.getText().trim());
                resource =
                        new DatabaseSubscription(
                                id,
                                title,
                                vendor,
                                seatCount,
                                baseTierFee,
                                includedCap,
                                overageRate,
                                contractYears);
            }

            store.addResource(resource);
            saveCsv(false);
            clearForm();
        } catch (NumberFormatException ex) {
            showError("Please enter valid numbers for numeric fields.");
        } catch (InvalidResourceException ex) {
            showError(ex.getMessage());
        }
    }

    private void clearForm() {
        view.idField.clear();
        view.titleField.clear();
        view.vendorField.clear();
        view.seatCountField.clear();
        view.pricePerSeatField.clear();
        view.newLicenseBox.setSelected(false);
        view.drmFeeField.clear();
        view.baseTierFeeField.clear();
        view.includedCapField.clear();
        view.overageRateField.clear();
        view.contractYearsField.clear();
    }

    private void deleteResource() {
        DigitalResource selected = view.listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a resource to delete.");
            return;
        }
        store.removeResource(selected);
        view.selectedCostLabel.setText("Selected: $0.00");
        saveCsv(false);
    }

    private void calcSelectedCost() {
        DigitalResource selected = view.listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a resource from the list first.");
            return;
        }
        double cost = selected.calculateAnnualCost();
        view.selectedCostLabel.setText(
                String.format(Locale.US, "Selected (%s): $%.2f", selected.getResourceId(), cost));
    }

    private void updateTotalCosts() {
        double total = 0.0;
        for (DigitalResource resource : store.getResources()) {
            total += resource.calculateAnnualCost();
        }
        view.totalCostLabel.setText(String.format(Locale.US, "Total Annual Cost: $%.2f", total));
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
            for (DigitalResource resource : store.getResources()) {
                out.println(resource.toCsvRow());
            }
            if (showPopup) {
                showInfo(
                        "Saved "
                                + store.getResources().size()
                                + " resource(s) to:\n"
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

        List<DigitalResource> loaded = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    loaded.add(DigitalResourceFactory.fromCsvRow(line));
                }
            }
            store.setResources(loaded);
        } catch (IOException | InvalidResourceException ex) {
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
