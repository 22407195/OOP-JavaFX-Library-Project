package models;

import java.util.Locale;

/**
 * LibraryAssistant child class of Staff abstract class.
 *
 * @author Parsa Roustaei
 */
public class LibraryAssistant extends Staff {
    private static final String STAFF_TYPE = "ASSISTANT";
    private static final double REGULAR_HOURS_LIMIT = 160.0;
    private static final double OVERTIME_MULTIPLIER = 1.5;
    private static final double WEEKEND_SHIFT_DIFFERENTIAL = 25.0;

    private double hoursWorked;
    private int weekendShifts;

    public LibraryAssistant(
            String staffId,
            String fullName,
            double baseRate,
            String shiftCode,
            double hoursWorked,
            int weekendShifts)
            throws InvalidStaffException {
        super(staffId, fullName, baseRate, shiftCode);
        setHoursWorked(hoursWorked);
        setWeekendShifts(weekendShifts);
    }

    @Override
    public double calculateMonthlySalary() {
        double regularHours;
        double overtimeHours;
        if (hoursWorked > REGULAR_HOURS_LIMIT) {
            regularHours = REGULAR_HOURS_LIMIT;
            overtimeHours = hoursWorked - REGULAR_HOURS_LIMIT;
        } else {
            regularHours = hoursWorked;
            overtimeHours = 0.0;
        }
        double regularPay = regularHours * getBaseRate();
        double overtimePay = overtimeHours * getBaseRate() * OVERTIME_MULTIPLIER;
        double weekendPay = weekendShifts * WEEKEND_SHIFT_DIFFERENTIAL;
        return regularPay + overtimePay + weekendPay;
    }

    @Override
    public String getStaffType() {
        return STAFF_TYPE;
    }

    @Override
    public String getDetailsSummary() {
        return String.format(Locale.US, "%.1f", hoursWorked)
                + " hrs | "
                + weekendShifts
                + " weekend shifts";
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
                String.format(Locale.US, "%.2f", hoursWorked),
                String.valueOf(weekendShifts));
    }

    public double getHoursWorked() {
        return hoursWorked;
    }

    public void setHoursWorked(double hoursWorked) throws InvalidStaffException {
        if (!Double.isFinite(hoursWorked) || hoursWorked < 0) {
            throw new InvalidStaffException(
                    "Hours worked must be a finite number and cannot be negative.");
        }
        this.hoursWorked = hoursWorked;
    }

    public int getWeekendShifts() {
        return weekendShifts;
    }

    public void setWeekendShifts(int weekendShifts) throws InvalidStaffException {
        if (weekendShifts < 0) {
            throw new InvalidStaffException("Weekend shifts cannot be negative.");
        }
        this.weekendShifts = weekendShifts;
    }
}