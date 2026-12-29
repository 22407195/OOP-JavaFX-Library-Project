package models;

import java.time.LocalDate;

/**
 * individual study space booking 
 * 
 * 
 * @author Yasin Hadavand 
 * 
 */

public class QuietPodBooking extends RoomBooking{
    private boolean needsMonitor;


    public QuietPodBooking(String bookingId, String memberId,
        LocalDate date, int hours, double baseHourlyRate,
        boolean needsMonitor) throws InvalidBookingException {

    super(bookingId, memberId, date, hours, baseHourlyRate);

    this.needsMonitor = needsMonitor;
    }


    public boolean isNeedsMonitor() {
    return needsMonitor;
    }

    public void setNeedsMonitor(boolean needsMonitor) {
    this.needsMonitor = needsMonitor;
    }

    @Override
    public double calculateBookingFee() {

    double fee =0;

    if (getHours()>2) {
        fee= (getHours()-2) * getBaseHourlyRate();
    }

    if (needsMonitor) {
        fee= fee + 5.0;
    }
            return fee;
    }


    @Override
        public String toCsvRow() {

    return "POD;" + getBookingId() + ";"
            + getMemberId() + ";"
            + getDate() + ";"
            + getHours() + ";"
            + getBaseHourlyRate() + ";"
            + needsMonitor;
        }
}
