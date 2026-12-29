package models;

/**
 * Custom exception for invalid booking data.
 *
 * @author Yasin Hadavand
 */
public class InvalidBookingException extends Exception {

    public InvalidBookingException(String message) {
        super(message);
    }
}