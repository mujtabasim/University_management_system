package models;

import filehandling.FileManager;
import interfaces.Manageable;

// Represents a department in the university
public class Department implements Manageable {
    private static final String FILE = "data/departments.txt";

    private String deptId;
    private String deptName;
    private String hodId;
    private int totalStudents;

    public Department(String deptId, String deptName, String hodId, int totalStudents) {
        this.deptId = deptId;
        this.deptName = deptName;
        this.hodId = hodId;
        this.totalStudents = totalStudents;
    }

    @Override
    public String getDetails() {
        return String.format("Department[%s] %s | HOD: %s | Students: %d", deptId, deptName, hodId, totalStudents);
    }

    @Override
    public void displayInfo() {
        System.out.println(getDetails());
    }

    @Override
    public void save() {
        // Save department record to file
        FileManager.saveRecord(FILE, toFileString());
    }

    @Override
    public boolean delete() {
        // Delete department using department ID
        return FileManager.deleteRecord(FILE, deptId);
    }

    // Convert object into file format
    public String toFileString() {
        return String.join("|", deptId, deptName, hodId, String.valueOf(totalStudents));
    }

    // Create Department object from a file record
    public static Department fromFileString(String line) {
        String[] p = line.split("\\|");
        if (p.length < 4) throw new IllegalArgumentException("Invalid department record: " + line);
        return new Department(p[0], p[1], p[2], Integer.parseInt(p[3]));
    }

    public String getDeptId() {
        return deptId;
    }

    public String getDeptName() {
        return deptName;
    }

    public String getHodId() {
        return hodId;
    }

    public int getTotalStudents() {
        return totalStudents;
    }
}