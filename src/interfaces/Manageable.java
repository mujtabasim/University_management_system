package interfaces;

// Common operations for all manageable entities in the system
public interface Manageable {
    String getDetails();      // Returns formatted information about the object
    void displayInfo();       // Prints object details
    void save();             // Saves object to storage
    boolean delete();        // Deletes object from storage
}