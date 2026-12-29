package models;

import java.time.LocalDate;
import java.util.Locale;

/**
 * @author Yasin Hadavand
 */
public class GroupRoomBooking extends RoomBooking {
    private static final String BOOKING_TYPE = "GROUP";

    private int attendeeCount;
    private boolean needsProjector;

    public GroupRoomBooking(
            String bookingId,
            String memberId,
            LocalDate date,
            int hours,
            double baseHourlyRate,
            int attendeeCount,
            boolean needsProjector)
            throws InvalidBookingException {
        super(bookingId, memberId, date, hours, baseHourlyRate);
        setAttendeeCount(attendeeCount);
        setNeedsProjector(needsProjector);
    }

    public int getAttendeeCount() {
        return attendeeCount;
    }

    public void setAttendeeCount(int attendeeCount) throws InvalidBookingException {
        if (attendeeCount < 2) {
            throw new InvalidBookingException("Attendee count must be at least 2.");
        }
        this.attendeeCount = attendeeCount;
    }

    public boolean isNeedsProjector() {
        return needsProjector;
    }

    public void setNeedsProjector(boolean needsProjector) {
        this.needsProjector = needsProjector;
    }

    @Override
    public double calculateBookingFee() {
        double fee = getBaseHourlyRate();
        if (attendeeCount > 4) {
            fee = fee + (attendeeCount - 4) * 3.0;
        }
        if (needsProjector) {
            fee = fee + 10.0;
        }
        return fee;
    }

    @Override
    public String getBookingType() {
        return BOOKING_TYPE;
    }

    @Override
    public String getDetailsSummary() {
        return attendeeCount + " attendees | " + (needsProjector ? "Projector" : "No Projector");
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
                String.valueOf(attendeeCount),
                String.valueOf(needsProjector));
    }
}
