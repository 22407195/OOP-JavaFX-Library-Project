package models;

import java.time.LocalDate;
import java.util.Locale;

/**
 * @author Yasin Hadavand
 */
public abstract class RoomBooking implements Exportable, Chargeable {

    private String bookingId;
    private String memberId;
    private LocalDate date;
    private int hours;
    private double baseHourlyRate;

    public RoomBooking(
            String bookingId,
            String memberId,
            LocalDate date,
            int hours,
            double baseHourlyRate)
            throws InvalidBookingException {
        setBookingId(bookingId);
        setMemberId(memberId);
        setDate(date);
        setHours(hours);
        setBaseHourlyRate(baseHourlyRate);
    }

    public abstract double calculateBookingFee();

    public abstract String getBookingType();

    public abstract String getDetailsSummary();

    @Override
    public double getChargeAmount() {
        return calculateBookingFee();
    }

    protected static String requireSafeText(String value, String fieldName)
            throws InvalidBookingException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidBookingException(fieldName + " cannot be empty.");
        }
        String trimmed = value.trim();
        if (trimmed.contains(";")) {
            throw new InvalidBookingException(fieldName + " cannot contain semicolons (;).");
        }
        return trimmed;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) throws InvalidBookingException {
        this.bookingId = requireSafeText(bookingId, "Booking ID");
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) throws InvalidBookingException {
        this.memberId = requireSafeText(memberId, "Member ID");
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) throws InvalidBookingException {
        if (date == null) {
            throw new InvalidBookingException("Booking date cannot be empty.");
        }
        this.date = date;
    }

    public int getHours() {
        return hours;
    }

    public void setHours(int hours) throws InvalidBookingException {
        if (hours <= 0) {
            throw new InvalidBookingException("Booking hours must be greater than 0.");
        }
        this.hours = hours;
    }

    public double getBaseHourlyRate() {
        return baseHourlyRate;
    }

    public void setBaseHourlyRate(double baseHourlyRate) throws InvalidBookingException {
        if (!Double.isFinite(baseHourlyRate) || baseHourlyRate <= 0) {
            throw new InvalidBookingException("Hourly rate must be a finite number greater than 0.");
        }
        this.baseHourlyRate = baseHourlyRate;
    }

    @Override
    public String toString() {
        return bookingId
                + " | Member: "
                + memberId
                + " ("
                + getBookingType()
                + ", "
                + date
                + ", "
                + hours
                + " hrs) | "
                + getDetailsSummary()
                + " | Fee: $"
                + String.format(Locale.US, "%.2f", calculateBookingFee());
    }
}
