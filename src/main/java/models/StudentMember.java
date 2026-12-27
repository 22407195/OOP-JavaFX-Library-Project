package models;

import java.util.Locale;

/**
 * @author Najmeh Alsadat Hashemizadeh Haghighi
 */
public class StudentMember extends LibraryMember {
    private int credits;
    private boolean hasScholarship;

    public StudentMember(
            String memberId,
            String fullName,
            String email,
            int joinYear,
            double baseFee,
            int credits,
            boolean hasScholarship)
            throws InvalidMemberException {
        super(memberId, fullName, email, joinYear, baseFee);
        setCredits(credits);
        setHasScholarship(hasScholarship);
    }

    @Override
    public double calculateAnnualFee() {
        double fee = getBaseFee();
        if (credits >= 15) {
            fee = fee * 0.75;
        } else if (credits >= 12) {
            fee = fee * 0.85;
        }
        if (hasScholarship) {
            fee = fee * 0.50;
        }
        return fee;
    }

    @Override
    public String getMemberType() {
        return "STUDENT";
    }

    @Override
    public String getDetailsSummary() {
        return credits + " credits | " + (hasScholarship ? "Scholarship" : "No Scholarship");
    }

    @Override
    public String toCsvRow() {
        return "STUDENT;"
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
                + credits
                + ";"
                + hasScholarship;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) throws InvalidMemberException {
        if (credits <= 0 || credits > 30) {
            throw new InvalidMemberException("Credits must be between 1 and 30.");
        }
        this.credits = credits;
    }

    public boolean isHasScholarship() {
        return hasScholarship;
    }

    public void setHasScholarship(boolean hasScholarship) {
        this.hasScholarship = hasScholarship;
    }
}
