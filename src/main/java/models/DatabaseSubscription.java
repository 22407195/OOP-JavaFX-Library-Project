package models;

import java.util.Locale;

/**
 * @author Sepeher Eydi Dalir
 */
public class DatabaseSubscription extends DigitalResource {
    private double baseTierFee;
    private int includedCap;
    private double overageRate;
    private int contractYears;

    public DatabaseSubscription(
            String resourceId,
            String title,
            String vendor,
            int seatCount,
            double baseTierFee,
            int includedCap,
            double overageRate,
            int contractYears)
            throws InvalidResourceException {
        super(resourceId, title, vendor, seatCount);
        setBaseTierFee(baseTierFee);
        setIncludedCap(includedCap);
        setOverageRate(overageRate);
        setContractYears(contractYears);
    }

    @Override
    public double calculateAnnualCost() {
        double cost = baseTierFee;
        if (getSeatCount() > includedCap) {
            cost = cost + ((getSeatCount() - includedCap) * overageRate);
        }
        if (contractYears >= 3) {
            cost = cost * 0.85;
        } else if (contractYears == 2) {
            cost = cost * 0.92;
        }
        return cost;
    }

    @Override
    public String getResourceType() {
        return "DATABASE";
    }

    @Override
    public String getDetailsSummary() {
        return String.format(
                Locale.US,
                "Base: $%.2f | Cap: %d | Overage: $%.2f/seat | %d yr(s)",
                baseTierFee,
                includedCap,
                overageRate,
                contractYears);
    }

    @Override
    public String toCsvRow() {
        return "DATABASE;"
                + getResourceId()
                + ";"
                + getTitle()
                + ";"
                + getVendor()
                + ";"
                + getSeatCount()
                + ";"
                + String.format(Locale.US, "%.2f", baseTierFee)
                + ";"
                + includedCap
                + ";"
                + String.format(Locale.US, "%.2f", overageRate)
                + ";"
                + contractYears;
    }

    public double getBaseTierFee() {
        return baseTierFee;
    }

    public void setBaseTierFee(double baseTierFee) throws InvalidResourceException {
        if (!Double.isFinite(baseTierFee) || baseTierFee <= 0) {
            throw new InvalidResourceException("Base tier fee must be greater than 0.");
        }
        this.baseTierFee = baseTierFee;
    }

    public int getIncludedCap() {
        return includedCap;
    }

    public void setIncludedCap(int includedCap) throws InvalidResourceException {
        if (includedCap <= 0) {
            throw new InvalidResourceException("Included cap must be greater than 0.");
        }
        this.includedCap = includedCap;
    }

    public double getOverageRate() {
        return overageRate;
    }

    public void setOverageRate(double overageRate) throws InvalidResourceException {
        if (!Double.isFinite(overageRate) || overageRate < 0) {
            throw new InvalidResourceException("Overage rate cannot be negative.");
        }
        this.overageRate = overageRate;
    }

    public int getContractYears() {
        return contractYears;
    }

    public void setContractYears(int contractYears) throws InvalidResourceException {
        if (contractYears < 1 || contractYears > 10) {
            throw new InvalidResourceException("Contract years must be between 1 and 10.");
        }
        this.contractYears = contractYears;
    }
}
