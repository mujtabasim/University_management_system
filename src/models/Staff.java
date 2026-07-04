package models;

import filehandling.FileManager;
import interfaces.Manageable;

// Represents a staff member in the university
public class Staff extends Person implements Manageable {
    private static final String FILE = "data/staff.txt";

    private String role;
    private String department;
    private String joiningDate;

    public Staff(String id, String name, String email, String phone, String role, String department, String joiningDate) {
        super(id, name, email, phone);
        this.role = role;
        this.department = department;
        this.joiningDate = joiningDate;
    }

    @Override
    public String getDetails() {
        return String.format("Staff[%s] %s | %s | Dept: %s | Joined: %s", getId(), getName(), role, department, joiningDate);
    }

    @Override
    public void displayInfo() {
        System.out.println(getDetails());
    }

    @Override
    public void save() {
        // Save staff record to file
        FileManager.saveRecord(FILE, toFileString());
    }

    @Override
    public boolean delete() {
        // Delete staff record using ID
        return FileManager.deleteRecord(FILE, getId());
    }

    // Convert object into file format
    public String toFileString() {
        return String.join("|", getId(), getName(), getEmail(), getPhone(), role, department, joiningDate);
    }

    // Create Staff object from a file record
    public static Staff fromFileString(String line) {
        String[] p = line.split("\\|");
        if (p.length < 7) throw new IllegalArgumentException("Invalid staff record: " + line);
        return new Staff(p[0], p[1], p[2], p[3], p[4], p[5], p[6]);
    }
}