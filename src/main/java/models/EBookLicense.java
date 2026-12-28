package models;

import java.util.Locale;

/**
 * @author Sepeher Eydi Dalir
 */
public class EBookLicense extends DigitalResource {
    private double pricePerSeat;
    private boolean isNewLicense;
    private double drmFee;

    public EBookLicense(
            String resourceId,
            String title,
            String vendor,
            int seatCount,
            double pricePerSeat,
            boolean isNewLicense,
            double drmFee)
            throws InvalidResourceException {
        super(resourceId, title, vendor, seatCount);
        setPricePerSeat(pricePerSeat);
        setNewLicense(isNewLicense);
        setDrmFee(drmFee);
    }

    @Override
    public double calculateAnnualCost() {
        double cost = getSeatCount() * pricePerSeat;
        if (getSeatCount() >= 50) {
            cost = cost * 0.80;
        } else if (getSeatCount() >= 20) {
            cost = cost * 0.90;
        }
        if (isNewLicense) {
            cost = cost + drmFee;
        }
        return cost;
    }

    @Override
    public String getResourceType() {
        return "EBOOK";
    }

    @Override
    public String getDetailsSummary() {
        return String.format(
                Locale.US,
                "$%.2f/seat | %s | DRM: $%.2f",
                pricePerSeat,
                isNewLicense ? "New License" : "Renewal",
                drmFee);
    }

    @Override
    public String toCsvRow() {
        return "EBOOK;"
                + getResourceId()
                + ";"
                + getTitle()
                + ";"
                + getVendor()
                + ";"
                + getSeatCount()
                + ";"
                + String.format(Locale.US, "%.2f", pricePerSeat)
                + ";"
                + isNewLicense
                + ";"
                + String.format(Locale.US, "%.2f", drmFee);
    }

    public double getPricePerSeat() {
        return pricePerSeat;
    }

    public void setPricePerSeat(double pricePerSeat) throws InvalidResourceException {
        if (!Double.isFinite(pricePerSeat) || pricePerSeat <= 0) {
            throw new InvalidResourceException("Price per seat must be greater than 0.");
        }
        this.pricePerSeat = pricePerSeat;
    }

    public boolean isNewLicense() {
        return isNewLicense;
    }

    public void setNewLicense(boolean isNewLicense) {
        this.isNewLicense = isNewLicense;
    }

    public double getDrmFee() {
        return drmFee;
    }

    public void setDrmFee(double drmFee) throws InvalidResourceException {
        if (!Double.isFinite(drmFee) || drmFee < 0) {
            throw new InvalidResourceException("DRM fee cannot be negative.");
        }
        this.drmFee = drmFee;
    }
}
