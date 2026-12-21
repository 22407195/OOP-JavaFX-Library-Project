package models;

/**
 * Custom invalidItem Exception
 * thrown when item data is invalid
 *
 * @author Iliya Ahmadi Poorzadeh
 */
public class InvalidItemException extends Exception {
    public InvalidItemException(String message) {
        super(message);
    }
}
