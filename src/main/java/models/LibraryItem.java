package models;

import java.time.Year;


/**
 * Abstract base class for all physical catalog items in the library.
 *
 * @author Iliya Ahmadi Poorzadeh
 */
public abstract class LibraryItem implements Exportable {
    private static final int MIN_PUBLICATION_YEAR = 1450;

    private String itemId;
    private String title;
    private double baseValue;
    private int yearPublished;

    public LibraryItem(String itemId, String title, double baseValue, int yearPublished)
            throws InvalidItemException {
        setItemId(itemId);
        setTitle(title);
        setBaseValue(baseValue);
        setYearPublished(yearPublished);
    }

    public abstract double calculateLateFee(int daysLate) throws InvalidItemException;

    public abstract String getItemType();

    public abstract String getDetailsSummary();

    protected static String requireSafeText(String value, String fieldName)
            throws InvalidItemException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidItemException(fieldName + " cannot be empty.");
        }
        String trimmed = value.trim();
        if (trimmed.contains(";")) {
            throw new InvalidItemException(fieldName + " cannot contain semicolons (;).");
        }
        return trimmed;
    }

    protected static void requireNonNegativeDays(int daysLate) throws InvalidItemException {
        if (daysLate < 0) {
            throw new InvalidItemException("Days late cannot be negative.");
        }
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) throws InvalidItemException {
        this.itemId = requireSafeText(itemId, "Item ID");
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) throws InvalidItemException {
        this.title = requireSafeText(title, "Title");
    }

    public double getBaseValue() {
        return baseValue;
    }

    public void setBaseValue(double baseValue) throws InvalidItemException {
        if (!Double.isFinite(baseValue) || baseValue <= 0) {
            throw new InvalidItemException("Base value must be a finite number greater than 0.");
        }
        this.baseValue = baseValue;
    }

    public int getYearPublished() {
        return yearPublished;
    }

    public void setYearPublished(int yearPublished) throws InvalidItemException {
        int currentYear = Year.now().getValue();
        if (yearPublished < MIN_PUBLICATION_YEAR || yearPublished > currentYear) {
            throw new InvalidItemException(
                    "Year published must be between " + MIN_PUBLICATION_YEAR + " and " + currentYear + ".");
        }
        this.yearPublished = yearPublished;
    }

    @Override
    public String toString() {
        return itemId + " - " + title + " (" + getItemType() + ", " + yearPublished + ")";
    }
}