package models;

/**
 * Factory class for constructing concrete Staff subclasses from CSV rows.
 *
 * @author Parsa Roustaei
 */
public final class StaffFactory {
    private StaffFactory() {}

    public static Staff fromCsvRow(String line) throws InvalidStaffException {
        if (line == null || line.trim().isEmpty()) {
            throw new InvalidStaffException("CSV row cannot be empty.");
        }

        String[] parts = line.trim().split(";", -1);
        if (parts.length != 7) {
            throw new InvalidStaffException("Invalid CSV row: expected 7 fields.");
        }

        String type = parts[0].trim();

        try {
            String staffId = parts[1];
            String fullName = parts[2];
            double baseRate = Double.parseDouble(parts[3].trim());
            String shiftCode = parts[4];

            if (type.equalsIgnoreCase("LIBRARIAN")) {
                double certAllowance = Double.parseDouble(parts[5].trim());
                int sectionsManaged = Integer.parseInt(parts[6].trim());
                return new Librarian(
                        staffId,
                        fullName,
                        baseRate,
                        shiftCode,
                        certAllowance,
                        sectionsManaged);
            }

            if (type.equalsIgnoreCase("ASSISTANT")) {
                double hoursWorked = Double.parseDouble(parts[5].trim());
                int weekendShifts = Integer.parseInt(parts[6].trim());
                return new LibraryAssistant(
                        staffId,
                        fullName,
                        baseRate,
                        shiftCode,
                        hoursWorked,
                        weekendShifts);
            }

            throw new InvalidStaffException("Unknown staff type: " + type);
        } catch (NumberFormatException ex) {
            throw new InvalidStaffException("Invalid number in CSV row: " + line);
        }
    }
}