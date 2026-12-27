package models;

import java.util.Locale;

/**
 * Abstract base class for all staff members in the library.
 *
 * @author Parsa Roustaei
 */
public abstract class Staff implements Exportable {
    private static final String[] VALID_SHIFTS = {"MORNING", "EVENING", "NIGHT"};

    private String staffId;
    private String fullName;
    private double baseRate;
    private String shiftCode;

    public Staff(String staffId, String fullName, double baseRate, String shiftCode)
            throws InvalidStaffException {
        setStaffId(staffId);
        setFullName(fullName);
        setBaseRate(baseRate);
        setShiftCode(shiftCode);
    }

    public abstract double calculateMonthlySalary();

    public abstract String getStaffType();

    public abstract String getDetailsSummary();

    protected static String requireSafeText(String value, String fieldName)
            throws InvalidStaffException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidStaffException(fieldName + " cannot be empty.");
        }
        String trimmed = value.trim();
        if (trimmed.contains(";")) {
            throw new InvalidStaffException(fieldName + " cannot contain semicolons (;).");
        }
        return trimmed;
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) throws InvalidStaffException {
        this.staffId = requireSafeText(staffId, "Staff ID");
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) throws InvalidStaffException {
        this.fullName = requireSafeText(fullName, "Full name");
    }

    public double getBaseRate() {
        return baseRate;
    }

    public void setBaseRate(double baseRate) throws InvalidStaffException {
        if (!Double.isFinite(baseRate) || baseRate <= 0) {
            throw new InvalidStaffException("Base rate must be a finite number greater than 0.");
        }
        this.baseRate = baseRate;
    }

    public String getShiftCode() {
        return shiftCode;
    }

    public void setShiftCode(String shiftCode) throws InvalidStaffException {
        String cleaned = requireSafeText(shiftCode, "Shift code");
        for (String validShift : VALID_SHIFTS) {
            if (validShift.equalsIgnoreCase(cleaned)) {
                this.shiftCode = validShift;
                return;
            }
        }
        throw new InvalidStaffException("Shift code must be MORNING, EVENING, or NIGHT.");
    }

    @Override
    public String toString() {
        return staffId
                + " - "
                + fullName
                + " ("
                + getStaffType()
                + ", "
                + shiftCode
                + ", $"
                + String.format(Locale.US, "%.2f", baseRate)
                + ") | "
                + getDetailsSummary();
    }
}