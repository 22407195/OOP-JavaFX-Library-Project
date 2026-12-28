package models;

/**
 * @author Sepeher Eydi Dalir
 */
public class DigitalResourceFactory {
    public static DigitalResource fromCsvRow(String line) throws InvalidResourceException {
        if (line == null || line.trim().isEmpty()) {
            throw new InvalidResourceException("CSV row cannot be empty.");
        }

        String[] parts = line.trim().split(";", -1);
        String type = parts[0].trim();

        try {
            if (type.equalsIgnoreCase("EBOOK")) {
                if (parts.length != 8) {
                    throw new InvalidResourceException("Invalid EBOOK CSV row: expected 8 fields.");
                }
                String id = parts[1];
                String title = parts[2];
                String vendor = parts[3];
                int seatCount = Integer.parseInt(parts[4].trim());
                double pricePerSeat = Double.parseDouble(parts[5].trim());
                boolean isNewLicense = Boolean.parseBoolean(parts[6].trim());
                double drmFee = Double.parseDouble(parts[7].trim());
                return new EBookLicense(id, title, vendor, seatCount, pricePerSeat, isNewLicense, drmFee);
            }

            if (type.equalsIgnoreCase("DATABASE")) {
                if (parts.length != 9) {
                    throw new InvalidResourceException("Invalid DATABASE CSV row: expected 9 fields.");
                }
                String id = parts[1];
                String title = parts[2];
                String vendor = parts[3];
                int seatCount = Integer.parseInt(parts[4].trim());
                double baseTierFee = Double.parseDouble(parts[5].trim());
                int includedCap = Integer.parseInt(parts[6].trim());
                double overageRate = Double.parseDouble(parts[7].trim());
                int contractYears = Integer.parseInt(parts[8].trim());
                return new DatabaseSubscription(
                        id, title, vendor, seatCount, baseTierFee, includedCap, overageRate, contractYears);
            }

            throw new InvalidResourceException("Unknown resource type: " + type);
        } catch (NumberFormatException ex) {
            throw new InvalidResourceException("Invalid number in resource CSV row: " + line);
        }
    }
}
