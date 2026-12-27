package models;

import java.util.Locale;

/**
 * Magazine child class of LibraryItem abstract class
 *
 * @author Iliya Ahmadi Poorzadeh
 */
public class Magazine extends LibraryItem {
  private static final double HANDLING_FEE = 1.50;
  private static final double DAILY_RATE = 0.75;
  private static final String ITEM_TYPE = "MAGAZINE";
  private static final String[] VALID_MONTHS = {
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
  };

  private int issueNumber;
  private String month;
  private boolean archived;

  public Magazine(
      String itemId,
      String title,
      double baseValue,
      int yearPublished,
      int issueNumber,
      String month,
      boolean archived)
      throws InvalidItemException {
    super(itemId, title, baseValue, yearPublished);
    setIssueNumber(issueNumber);
    setMonth(month);
    setArchived(archived);
  }

  @Override
  public double calculateLateFee(int daysLate) throws InvalidItemException {
    requireNonNegativeDays(daysLate);
    if (daysLate == 0) {
      return 0.0;
    }
    double fee = HANDLING_FEE + (daysLate * DAILY_RATE);
    return archived ? fee * 2.0 : fee;
  }

  @Override
  public String getItemType() {
    return ITEM_TYPE;
  }

  @Override
  public String getDetailsSummary() {
    return "Issue #" + issueNumber + " | " + month + (archived ? " | Archived" : " | Current");
  }

  @Override
  public String toCsvRow() {
    return String.join(
        ";",
        ITEM_TYPE,
        getItemId(),
        getTitle(),
        String.format(Locale.US, "%.2f", getBaseValue()),
        String.valueOf(getYearPublished()),
        String.valueOf(issueNumber),
        month,
        String.valueOf(archived));
  }

  public int getIssueNumber() {
    return issueNumber;
  }

  public void setIssueNumber(int issueNumber) throws InvalidItemException {
    if (issueNumber <= 0) {
      throw new InvalidItemException("Issue number must be greater than 0.");
    }
    this.issueNumber = issueNumber;
  }

  public String getMonth() {
    return month;
  }

  public void setMonth(String month) throws InvalidItemException {
    String cleaned = requireSafeText(month, "Month");
    for (String validMonth : VALID_MONTHS) {
      if (validMonth.equalsIgnoreCase(cleaned)) {
        this.month = validMonth;
        return;
      }
    }
    throw new InvalidItemException("Month must be a valid full month name Like January");
  }

  public boolean isArchived() {
    return archived;
  }

  public void setArchived(boolean archived) {
    this.archived = archived;
  }
}
