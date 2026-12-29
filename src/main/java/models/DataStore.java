package models;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Iliya Ahmadi Poorzadeh
 */
public class DataStore {
    private static DataStore instance;

    private final List<LibraryItem> items = new ArrayList<>();
    private final List<LibraryMember> members = new ArrayList<>();
    private final List<Staff> staff = new ArrayList<>();
    private final List<DigitalResource> resources = new ArrayList<>();
    private final List<DataChangeListener> listeners = new ArrayList<>();
    private final List<RoomBooking> bookings = new ArrayList<>();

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

    public List<LibraryMember> getMembers() {
        return members;
    }

    public void addMember(LibraryMember member) throws InvalidMemberException {
        for (LibraryMember existing : members) {
            if (existing.getMemberId().equalsIgnoreCase(member.getMemberId())) {
                throw new InvalidMemberException("Duplicate Member ID: " + member.getMemberId());
            }
        }
        members.add(member);
        notifyListeners();
    }

    public void removeMember(LibraryMember member) {
        if (members.remove(member)) {
            notifyListeners();
        }
    }

    public void setMembers(List<LibraryMember> newMembers) throws InvalidMemberException {
        List<LibraryMember> validated = new ArrayList<>();
        for (LibraryMember member : newMembers) {
            for (LibraryMember existing : validated) {
                if (existing.getMemberId().equalsIgnoreCase(member.getMemberId())) {
                    throw new InvalidMemberException("Duplicate Member ID: " + member.getMemberId());
                }
            }
            validated.add(member);
        }
        members.clear();
        members.addAll(validated);
        notifyListeners();
    }

    public List<Staff> getStaff() {
        return staff;
    }

    public void addStaff(Staff member) throws InvalidStaffException {
        for (Staff existing : staff) {
            if (existing.getStaffId().equalsIgnoreCase(member.getStaffId())) {
                throw new InvalidStaffException("Duplicate Staff ID: " + member.getStaffId());
            }
        }
        staff.add(member);
        notifyListeners();
    }

    public void removeStaff(Staff member) {
        if (staff.remove(member)) {
            notifyListeners();
        }
    }

    public void setStaff(List<Staff> newStaff) throws InvalidStaffException {
        List<Staff> validated = new ArrayList<>();
        for (Staff member : newStaff) {
            for (Staff existing : validated) {
                if (existing.getStaffId().equalsIgnoreCase(member.getStaffId())) {
                    throw new InvalidStaffException(
                            "Duplicate Staff ID: " + member.getStaffId());
                }
            }
            validated.add(member);
        }
        staff.clear();
        staff.addAll(validated);
        notifyListeners();
    }

    public List<DigitalResource> getResources() {
        return resources;
    }

    public void addResource(DigitalResource resource) throws InvalidResourceException {
        for (DigitalResource existing : resources) {
            if (existing.getResourceId().equalsIgnoreCase(resource.getResourceId())) {
                throw new InvalidResourceException("Duplicate Resource ID: " + resource.getResourceId());
            }
        }
        resources.add(resource);
        notifyListeners();
    }

    public void removeResource(DigitalResource resource) {
        if (resources.remove(resource)) {
            notifyListeners();
        }
    }

    public void setResources(List<DigitalResource> newResources) throws InvalidResourceException {
        List<DigitalResource> validated = new ArrayList<>();
        for (DigitalResource resource : newResources) {
            for (DigitalResource existing : validated) {
                if (existing.getResourceId().equalsIgnoreCase(resource.getResourceId())) {
                    throw new InvalidResourceException("Duplicate Resource ID: " + resource.getResourceId());
                }
            }
            validated.add(resource);
        }
        resources.clear();
        resources.addAll(validated);
        notifyListeners();
    }


    public List<RoomBooking> getBookings() {
        return bookings;
    }

    public void addBooking(RoomBooking booking) throws InvalidBookingException {
        for (RoomBooking existing : bookings) {
            if (existing.getBookingId().equalsIgnoreCase(booking.getBookingId())) {
                throw new InvalidBookingException("Duplicate Booking ID: " + booking.getBookingId());
            }
        }
        bookings.add(booking);
        notifyListeners();
    }

    public void removeBooking(RoomBooking booking) {
        if (bookings.remove(booking)) {
            notifyListeners();
        }
    }

    public void setBookings(List<RoomBooking> newBookings) throws InvalidBookingException {
        List<RoomBooking> validated = new ArrayList<>();
        for (RoomBooking booking : newBookings) {
            for (RoomBooking existing : validated) {
                if (existing.getBookingId().equalsIgnoreCase(booking.getBookingId())) {
                    throw new InvalidBookingException(
                            "Duplicate Booking ID: " + booking.getBookingId());
                }
            }
            validated.add(booking);
        }
        bookings.clear();
        bookings.addAll(validated);
        notifyListeners();
    }
}
