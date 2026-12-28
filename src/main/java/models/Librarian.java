package models;

import java.util.Locale;

/**
 * Librarian child class of Staff abstract class.
 *
 * @author Parsa Roustaei
 */
public class Librarian extends Staff {
    private static final String STAFF_TYPE = "LIBRARIAN";
    private static final double SECTION_BONUS = 150.0;

    private double certAllowance;
    private int sectionsManaged;

    public Librarian(
            String staffId,
            String fullName,
            double baseRate,
            String shiftCode,
            double certAllowance,
            int sectionsManaged)
            throws InvalidStaffException {
        super(staffId, fullName, baseRate, shiftCode);
        setCertAllowance(certAllowance);
        setSectionsManaged(sectionsManaged);
    }

    @Override
    public double calculateMonthlySalary() {
        return getBaseRate() + certAllowance + (sectionsManaged * SECTION_BONUS);
    }

    @Override
    public String getStaffType() {
        return STAFF_TYPE;
    }

    @Override
    public String getDetailsSummary() {
        return "Cert: $"
                + String.format(Locale.US, "%.2f", certAllowance)
                + " | "
                + sectionsManaged
                + " sections";
    }

    @Override
    public String toCsvRow() {
        return String.join(
                ";",
                STAFF_TYPE,
                getStaffId(),
                getFullName(),
                String.format(Locale.US, "%.2f", getBaseRate()),
                getShiftCode(),
                String.format(Locale.US, "%.2f", certAllowance),
                String.valueOf(sectionsManaged));
    }

    public double getCertAllowance() {
        return certAllowance;
    }

    public void setCertAllowance(double certAllowance) throws InvalidStaffException {
        if (!Double.isFinite(certAllowance) || certAllowance < 0) {
            throw new InvalidStaffException(
                    "Certification allowance must be a finite number and cannot be negative.");
        }
        this.certAllowance = certAllowance;
    }

    public int getSectionsManaged() {
        return sectionsManaged;
    }

    public void setSectionsManaged(int sectionsManaged) throws InvalidStaffException {
        if (sectionsManaged < 0) {
            throw new InvalidStaffException("Sections managed cannot be negative.");
        }
        this.sectionsManaged = sectionsManaged;
    }
}