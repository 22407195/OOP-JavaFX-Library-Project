package models;
import java.time.LocalDate;


/**
 * group  room booking
 * 
 * 
 * @author Yasin Hadavand
 */

public class GroupRoomBooking extends RoomBooking{
    private int attendeeCount ;
    private boolean needsProjector;



    public GroupRoomBooking(String bookingId, String memberId,
        LocalDate date, int hours, double baseHourlyRate,
        int attendeeCount, boolean needsProjector)
        throws InvalidBookingException {

    super(bookingId, memberId, date, hours, baseHourlyRate);

    setAttendeeCount(attendeeCount);
    this.needsProjector = needsProjector;
    }


    public int getAttendeeCount() {
    return attendeeCount;
}

    public void setAttendeeCount(int attendeeCount)
        throws InvalidBookingException {
    if (attendeeCount < 2) {
        throw new InvalidBookingException("Invalid attendee count");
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
    public String toCsvRow() {  

    return "GROUP;" + getBookingId() + ";"
            + getMemberId() + ";"
            + getDate() + ";"
            + getHours() + ";"
            + getBaseHourlyRate() + ";"
            + attendeeCount + ";"
            + needsProjector;
    }




}
