package models;

/**
 * Custom exception for invalid staff data.
 *
 * @author Parsa Roustaei
 */
public class InvalidStaffException extends Exception {

    public InvalidStaffException(String message) {
        super(message);
    }
}