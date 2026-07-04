package models;

import filehandling.FileManager;
import interfaces.Manageable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Represents a faculty member
public class Faculty extends Person implements Manageable {
    private static final String FILE = "data/faculty.txt";

    private String designation;
    private String specialization;
    private String department;
    private List<String> assignedCourses;

    public Faculty(String id, String name, String email, String phone,
                   String designation, String specialization, String department,
                   List<String> assignedCourses) {
        super(id, name, email, phone);
        this.designation = designation;
        this.specialization = specialization;
        this.department = department;
        this.assignedCourses = assignedCourses == null ? new ArrayList<>() : assignedCourses;
    }

    @Override
    public String getDetails() {
        return String.format("Faculty[%s] %s | %s | %s | Dept: %s | Courses: %s",
                getId(), getName(), designation, specialization, department, assignedCourses);
    }

    @Override
    public void displayInfo() {
        System.out.println(getDetails());
    }

    // Save faculty record to file
    @Override
    public void save() {
        FileManager.saveRecord(FILE, toFileString());
    }

    // Delete faculty record using faculty ID
    @Override
    public boolean delete() {
        return FileManager.deleteRecord(FILE, getId());
    }

    // Convert object into file storage format
    public String toFileString() {
        return String.join("|",
                getId(), getName(), getEmail(), getPhone(),
                designation, specialization, department, String.join(",", assignedCourses));
    }

    // Create Faculty object from a file record
    public static Faculty fromFileString(String line) {
        String[] p = line.split("\\|");

        if (p.length < 7) {
            throw new IllegalArgumentException("Invalid faculty record: " + line);
        }

        List<String> courses = p.length > 7 && !p[7].isBlank()
                ? Arrays.asList(p[7].split(","))
                : new ArrayList<>();

        return new Faculty(p[0], p[1], p[2], p[3], p[4], p[5], p[6], new ArrayList<>(courses));
    }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public List<String> getAssignedCourses() { return assignedCourses; }
    public void setAssignedCourses(List<String> assignedCourses) { this.assignedCourses = assignedCourses; }
}