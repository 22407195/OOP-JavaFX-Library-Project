package models;

import java.time.LocalDate;
import java.util.Locale;

/**
 * @author Yasin Hadavand
 */
public class QuietPodBooking extends RoomBooking {
    private static final String BOOKING_TYPE = "POD";

    private boolean needsMonitor;

    public QuietPodBooking(
            String bookingId,
            String memberId,
            LocalDate date,
            int hours,
            double baseHourlyRate,
            boolean needsMonitor)
            throws InvalidBookingException {
        super(bookingId, memberId, date, hours, baseHourlyRate);
        setNeedsMonitor(needsMonitor);
    }

    public boolean isNeedsMonitor() {
        return needsMonitor;
    }

    public void setNeedsMonitor(boolean needsMonitor) {
        this.needsMonitor = needsMonitor;
    }

    @Override
    public double calculateBookingFee() {
        double fee = 0.0;
        if (getHours() > 2) {
            fee = (getHours() - 2) * getBaseHourlyRate();
        }
        if (needsMonitor) {
            fee = fee + 5.0;
        }
        return fee;
    }

    @Override
    public String getBookingType() {
        return BOOKING_TYPE;
    }

    @Override
    public String getDetailsSummary() {
        return needsMonitor ? "Monitor" : "No Monitor";
    }

    @Override
    public String toCsvRow() {
        return String.join(
                ";",
                BOOKING_TYPE,
                getBookingId(),
                getMemberId(),
                String.valueOf(getDate()),
                String.valueOf(getHours()),
                String.format(Locale.US, "%.2f", getBaseHourlyRate()),
                String.valueOf(needsMonitor));
    }
}
