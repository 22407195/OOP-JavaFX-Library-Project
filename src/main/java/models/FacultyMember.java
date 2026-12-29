package models;

import java.util.Locale;

/**
 * @author Najmeh Alsadat Hashemizadeh Haghighi
 */
public class FacultyMember extends LibraryMember {
    private String department;
    private boolean tenured;

    public FacultyMember(
            String memberId,
            String fullName,
            String email,
            int joinYear,
            double baseFee,
            String department,
            boolean tenured)
            throws InvalidMemberException {
        super(memberId, fullName, email, joinYear, baseFee);
        setDepartment(department);
        setTenured(tenured);
    }

    @Override
    public double calculateAnnualFee() {
        if (tenured) {
            return 0.0;
        }
        double rate = 0.60;
        if (department.equalsIgnoreCase("Research") || department.equalsIgnoreCase("Library")) {
            rate = 0.40;
        }
        return getBaseFee() * rate;
    }

    @Override
    public String getMemberType() {
        return "FACULTY";
    }

    @Override
    public String getDetailsSummary() {
        return "Dept: " + department + " | " + (tenured ? "Tenured" : "Non-Tenured");
    }

    @Override
    public String toCsvRow() {
        return "FACULTY;"
                + getMemberId()
                + ";"
                + getFullName()
                + ";"
                + getEmail()
                + ";"
                + getJoinYear()
                + ";"
                + String.format(Locale.US, "%.2f", getBaseFee())
                + ";"
                + department
                + ";"
                + tenured;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) throws InvalidMemberException {
        this.department = validateText(department, "Department");
    }

    public boolean isTenured() {
        return tenured;
    }

    public void setTenured(boolean tenured) {
        this.tenured = tenured;
    }
}
