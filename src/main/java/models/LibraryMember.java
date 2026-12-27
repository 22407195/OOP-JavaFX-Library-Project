package models;

import java.time.Year;
import java.util.Locale;

/**
 * @author Najmeh Alsadat Hashemizadeh Haghighi
 */
public abstract class LibraryMember implements Exportable, Chargeable {
    private String memberId;
    private String fullName;
    private String email;
    private int joinYear;
    private double baseFee;

    public LibraryMember(String memberId, String fullName, String email, int joinYear, double baseFee)
            throws InvalidMemberException {
        setMemberId(memberId);
        setFullName(fullName);
        setEmail(email);
        setJoinYear(joinYear);
        setBaseFee(baseFee);
    }

    public abstract double calculateAnnualFee();

    public abstract String getMemberType();

    public abstract String getDetailsSummary();

    @Override
    public double getChargeAmount() {
        return calculateAnnualFee();
    }

    protected static String validateText(String value, String fieldName) throws InvalidMemberException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidMemberException(fieldName + " cannot be empty.");
        }
        String trimmed = value.trim();
        if (trimmed.contains(";")) {
            throw new InvalidMemberException(fieldName + " cannot contain ';'.");
        }
        return trimmed;
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) throws InvalidMemberException {
        this.memberId = validateText(memberId, "Member ID");
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) throws InvalidMemberException {
        this.fullName = validateText(fullName, "Full name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws InvalidMemberException {
        String cleaned = validateText(email, "Email");
        int atIndex = cleaned.indexOf('@');
        int dotIndex = cleaned.lastIndexOf('.');
        if (atIndex <= 0 || dotIndex <= atIndex + 1 || dotIndex >= cleaned.length() - 1) {
            throw new InvalidMemberException("Please enter a valid email address.");
        }
        this.email = cleaned;
    }

    public int getJoinYear() {
        return joinYear;
    }

    public void setJoinYear(int joinYear) throws InvalidMemberException {
        int currentYear = Year.now().getValue();
        if (joinYear < 1970 || joinYear > currentYear) {
            throw new InvalidMemberException("Join year must be between 1970 and " + currentYear + ".");
        }
        this.joinYear = joinYear;
    }

    public double getBaseFee() {
        return baseFee;
    }

    public void setBaseFee(double baseFee) throws InvalidMemberException {
        if (!Double.isFinite(baseFee) || baseFee <= 0) {
            throw new InvalidMemberException("Base fee must be greater than 0.");
        }
        this.baseFee = baseFee;
    }

    @Override
    public String toString() {
        return memberId
                + " - "
                + fullName
                + " ("
                + getMemberType()
                + ", "
                + email
                + ", Joined "
                + joinYear
                + ") | "
                + getDetailsSummary()
                + " | Annual Fee: $"
                + String.format(Locale.US, "%.2f", calculateAnnualFee());
    }
}
