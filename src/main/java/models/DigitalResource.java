package models;

import java.util.Locale;

/**
 * @author Sepeher Eydi Dalir
 */
public abstract class DigitalResource implements Exportable, Chargeable {
    private String resourceId;
    private String title;
    private String vendor;
    private int seatCount;

    public DigitalResource(String resourceId, String title, String vendor, int seatCount)
            throws InvalidResourceException {
        setResourceId(resourceId);
        setTitle(title);
        setVendor(vendor);
        setSeatCount(seatCount);
    }

    public abstract double calculateAnnualCost();

    public abstract String getResourceType();

    public abstract String getDetailsSummary();

    @Override
    public double getChargeAmount() {
        return calculateAnnualCost();
    }

    protected static String validateText(String value, String fieldName)
            throws InvalidResourceException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidResourceException(fieldName + " cannot be empty.");
        }
        String trimmed = value.trim();
        if (trimmed.contains(";")) {
            throw new InvalidResourceException(fieldName + " cannot contain ';'.");
        }
        return trimmed;
    }

    public String getResourceId() {
        return resourceId;
    }

    public void setResourceId(String resourceId) throws InvalidResourceException {
        this.resourceId = validateText(resourceId, "Resource ID");
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) throws InvalidResourceException {
        this.title = validateText(title, "Title");
    }

    public String getVendor() {
        return vendor;
    }

    public void setVendor(String vendor) throws InvalidResourceException {
        this.vendor = validateText(vendor, "Vendor");
    }

    public int getSeatCount() {
        return seatCount;
    }

    public void setSeatCount(int seatCount) throws InvalidResourceException {
        if (seatCount <= 0) {
            throw new InvalidResourceException("Seat count must be greater than 0.");
        }
        this.seatCount = seatCount;
    }

    @Override
    public String toString() {
        return resourceId
                + " - "
                + title
                + " ("
                + getResourceType()
                + ", "
                + vendor
                + ", "
                + seatCount
                + " seats) | "
                + getDetailsSummary()
                + " | Annual Cost: $"
                + String.format(Locale.US, "%.2f", calculateAnnualCost());
    }
}
