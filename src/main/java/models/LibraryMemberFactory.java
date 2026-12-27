package models;

/**
 * @author Najmeh Alsadat Hashemizadeh Haghighi
 */
public class LibraryMemberFactory {
    public static LibraryMember fromCsvRow(String line) throws InvalidMemberException {
        if (line == null || line.trim().isEmpty()) {
            throw new InvalidMemberException("CSV row cannot be empty.");
        }

        String[] parts = line.trim().split(";", -1);
        if (parts.length != 8) {
            throw new InvalidMemberException("Invalid member CSV row: expected 8 fields.");
        }

        String type = parts[0].trim();
        try {
            String id = parts[1];
            String fullName = parts[2];
            String email = parts[3];
            int joinYear = Integer.parseInt(parts[4].trim());
            double baseFee = Double.parseDouble(parts[5].trim());

            if (type.equalsIgnoreCase("STUDENT")) {
                int credits = Integer.parseInt(parts[6].trim());
                boolean scholarship = Boolean.parseBoolean(parts[7].trim());
                return new StudentMember(id, fullName, email, joinYear, baseFee, credits, scholarship);
            }

            if (type.equalsIgnoreCase("FACULTY")) {
                String department = parts[6];
                boolean tenured = Boolean.parseBoolean(parts[7].trim());
                return new FacultyMember(id, fullName, email, joinYear, baseFee, department, tenured);
            }

            throw new InvalidMemberException("Unknown member type: " + type);
        } catch (NumberFormatException ex) {
            throw new InvalidMemberException("Invalid number in member CSV row: " + line);
        }
    }
}
