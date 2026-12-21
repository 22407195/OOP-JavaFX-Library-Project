package models;

import java.util.Locale;

/**
 * Book child class of LibraryItem abstract class
 *
 * @author Iliya Ahmadi Poorzadeh
 */
public class Book extends LibraryItem {
  private static final int GRACE_DAYS = 3;
  private static final double DAILY_RATE = 0.50;
  private static final String ITEM_TYPE = "BOOK";

  private String author;
  private String isbn;
  private int pages;

  public Book(
      String itemId,
      String title,
      double baseValue,
      int yearPublished,
      String author,
      String isbn,
      int pages)
      throws InvalidItemException {
    super(itemId, title, baseValue, yearPublished);
    setAuthor(author);
    setIsbn(isbn);
    setPages(pages);
  }

  @Override
  public double calculateLateFee(int daysLate) throws InvalidItemException {
    requireNonNegativeDays(daysLate);
    if (daysLate <= GRACE_DAYS) {
      return 0.0;
    }
    double fee = (daysLate - GRACE_DAYS) * DAILY_RATE;
    if (fee >= getBaseValue()) return getBaseValue();
    return fee;
  }

  @Override
  public String getItemType() {
    return ITEM_TYPE;
  }

  @Override
  public String getDetailsSummary() {
    return author + " | ISBN: " + isbn + " | " + pages + " pages.";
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
        author,
        isbn,
        String.valueOf(pages));
  }

  public String getAuthor() {
    return author;
  }

  public void setAuthor(String author) throws InvalidItemException {
    this.author = requireSafeText(author, "Author");
  }

  public String getIsbn() {
    return isbn;
  }

  public void setIsbn(String isbn) throws InvalidItemException {
    String cleanedIsbn = requireSafeText(isbn, "ISBN");
    cleanedIsbn = cleanedIsbn.replace("-", "").replace(" ", "");

    int len = cleanedIsbn.length();
    if (len != 10 && len != 13) {
      throw new InvalidItemException("ISBN must be 10 digits (ending in digit or X) or 13 digits.");
    }

    for (int i = 0; i < len - 1; i++) {
      if (!Character.isDigit(cleanedIsbn.charAt(i))) {
        throw new InvalidItemException(
            "ISBN must be 10 digits (ending in digit or X) or 13 digits.");
      }
    }

    char last = cleanedIsbn.charAt(len - 1);
    if (!(Character.isDigit(last) || (len == 10 && (last == 'X' || last == 'x')))) {
      throw new InvalidItemException("ISBN must be 10 digits (ending in digit or X) or 13 digits.");
    }

    this.isbn = cleanedIsbn;
  }

  public int getPages() {
    return pages;
  }

  public void setPages(int pages) throws InvalidItemException {
    if (pages <= 0) {
      throw new InvalidItemException("Page count must be greater than 0.");
    }
    this.pages = pages;
  }
}
