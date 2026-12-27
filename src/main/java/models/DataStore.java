package models;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Iliya Ahmadi Poorzadeh
 */
public class DataStore {
  private static DataStore instance;

  private final List<LibraryItem> items = new ArrayList<>();
  private final List<DataChangeListener> listeners = new ArrayList<>();

  private DataStore() {}

  public static DataStore getInstance() {
    if (instance == null) {
      instance = new DataStore();
    }
    return instance;
  }

  public void addListener(DataChangeListener listener) {
    if (listener != null && !listeners.contains(listener)) {
      listeners.add(listener);
    }
  }

  private void notifyListeners() {
    for (DataChangeListener listener : listeners) {
      listener.onDataChanged();
    }
  }

  public List<LibraryItem> getItems() {
    return items;
  }

  public void addItem(LibraryItem item) throws InvalidItemException {
    for (LibraryItem existing : items) {
      if (existing.getItemId().equalsIgnoreCase(item.getItemId())) {
        throw new InvalidItemException("Duplicate Item ID: " + item.getItemId());
      }
    }
    items.add(item);
    notifyListeners();
  }

  public void removeItem(LibraryItem item) {
    if (items.remove(item)) {
      notifyListeners();
    }
  }

  public void setItems(List<LibraryItem> newItems) throws InvalidItemException {
    List<LibraryItem> validated = new ArrayList<>();
    for (LibraryItem item : newItems) {
      for (LibraryItem existing : validated) {
        if (existing.getItemId().equalsIgnoreCase(item.getItemId())) {
          throw new InvalidItemException("Duplicate Item ID: " + item.getItemId());
        }
      }
      validated.add(item);
    }
    items.clear();
    items.addAll(validated);
    notifyListeners();
  }
}
