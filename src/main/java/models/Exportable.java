package models;

/**
 * Shared interface for objects that can be serialized to CSV row
 *
 * @author Iliya Ahmadi Poorzadeh
 */
public interface Exportable {
    String toCsvRow();
}