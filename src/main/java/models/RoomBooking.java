package models;

import java.time.LocalDate;

/**
 * RoomBooking - Study room reservation.
 *
 * @author Yasin Hadavand
 */
public abstract class RoomBooking implements Exportable, Chargeable {

    private String bookingId;
    private String memberId;
    private LocalDate date;
    private int hours;
    private double baseHourlyRate;

    public RoomBooking(String bookingId, String memberId,
            LocalDate date, int hours, double baseHourlyRate)
            throws InvalidBookingException {

        setBookingId(bookingId);
        setMemberId(memberId);
        setDate(date);
        setHours(hours);
        setBaseHourlyRate(baseHourlyRate);
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId)
            throws InvalidBookingException {

        if (bookingId == null || bookingId.isBlank()) {
            throw new InvalidBookingException("Invalid booking ID");
        }

        this.bookingId = bookingId;
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId)
            throws InvalidBookingException {

        if (memberId == null || memberId.isBlank()) {
            throw new InvalidBookingException("Invalid member ID");
        }

        this.memberId = memberId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date)
            throws InvalidBookingException {

        if (date == null) {
            throw new InvalidBookingException("Invalid booking date");
        }

        this.date = date;
    }

    public int getHours() {
        return hours;
    }

    public void setHours(int hours)
            throws InvalidBookingException {

        if (hours <= 0) {
            throw new InvalidBookingException("Invalid hours");
        }

        this.hours = hours;
    }

    public double getBaseHourlyRate() {
        return baseHourlyRate;
    }

    public void setBaseHourlyRate(double baseHourlyRate)
            throws InvalidBookingException {

        if (baseHourlyRate <= 0 || !Double.isFinite(baseHourlyRate)) {
            throw new InvalidBookingException("Invalid hourly rate");
        }

        this.baseHourlyRate = baseHourlyRate;
    }

    public abstract double calculateBookingFee();

    @Override
    public double getChargeAmount() {
        return calculateBookingFee();
    }
}