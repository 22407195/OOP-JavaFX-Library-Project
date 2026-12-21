package models;

/**
 * Factory class for constructing concrete LibraryItem subclasses from CSV rows.
 *
 * @author Iliya Ahmadi Poorzadeh
 */
public final class LibraryItemFactory {
  private LibraryItemFactory() {}

  public static LibraryItem fromCsvRow(String line) throws InvalidItemException {
    if (line == null || line.trim().isEmpty()) {
      throw new InvalidItemException("CSV row cannot be empty.");
    }

    String[] parts = line.trim().split(";", -1);
    if (parts.length != 8) {
      throw new InvalidItemException("Invalid CSV row: expected 8 fields.");
    }

    String type = parts[0].trim();

    try {
      String id = parts[1];
      String title = parts[2];
      double baseValue = Double.parseDouble(parts[3].trim());
      int year = Integer.parseInt(parts[4].trim());

      if (type.equalsIgnoreCase("BOOK")) {
        int pages = Integer.parseInt(parts[7].trim());
        return new Book(id, title, baseValue, year, parts[5], parts[6], pages);
      }

      if (type.equalsIgnoreCase("MAGAZINE")) {
        int issueNumber = Integer.parseInt(parts[5].trim());
        boolean archived = Boolean.parseBoolean(parts[7].trim());
        return new Magazine(id, title, baseValue, year, issueNumber, parts[6], archived);
      }

      throw new InvalidItemException("Unknown item type: " + type);
    } catch (NumberFormatException ex) {
      throw new InvalidItemException("Invalid number in CSV row: " + line);
    }
  }
}
