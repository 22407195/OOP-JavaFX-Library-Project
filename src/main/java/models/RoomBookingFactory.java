package models;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * @author Yasin Hadavand
 */
public final class RoomBookingFactory {
    private RoomBookingFactory() {}

    public static RoomBooking fromCsvRow(String line) throws InvalidBookingException {
        if (line == null || line.trim().isEmpty()) {
            throw new InvalidBookingException("CSV row cannot be empty.");
        }

        String[] parts = line.trim().split(";", -1);
        String type = parts[0].trim();

        try {
            if (type.equalsIgnoreCase("POD")) {
                if (parts.length != 7) {
                    throw new InvalidBookingException("Invalid POD CSV row: expected 7 fields.");
                }
                String bookingId = parts[1];
                String memberId = parts[2];
                LocalDate date = LocalDate.parse(parts[3].trim());
                int hours = Integer.parseInt(parts[4].trim());
                double rate = Double.parseDouble(parts[5].trim());
                boolean needsMonitor = parseStrictBoolean(parts[6].trim());
                return new QuietPodBooking(bookingId, memberId, date, hours, rate, needsMonitor);
            }

            if (type.equalsIgnoreCase("GROUP")) {
                if (parts.length != 8) {
                    throw new InvalidBookingException("Invalid GROUP CSV row: expected 8 fields.");
                }
                String bookingId = parts[1];
                String memberId = parts[2];
                LocalDate date = LocalDate.parse(parts[3].trim());
                int hours = Integer.parseInt(parts[4].trim());
                double rate = Double.parseDouble(parts[5].trim());
                int attendees = Integer.parseInt(parts[6].trim());
                boolean needsProjector = parseStrictBoolean(parts[7].trim());
                return new GroupRoomBooking(
                        bookingId, memberId, date, hours, rate, attendees, needsProjector);
            }

            throw new InvalidBookingException("Unknown booking type: " + type);
        } catch (NumberFormatException | DateTimeParseException ex) {
            throw new InvalidBookingException("Invalid value in booking CSV row: " + line);
        }
    }

    private static boolean parseStrictBoolean(String value) throws InvalidBookingException {
        if (!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false")) {
            throw new InvalidBookingException("Invalid boolean value: " + value);
        }
        return Boolean.parseBoolean(value);
    }
}
