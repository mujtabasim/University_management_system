package models;

import filehandling.FileManager;
import interfaces.Manageable;

// Represents a course in the system
public class Course implements Manageable {
    private static final String FILE = "data/courses.txt";

    private String courseCode;
    private String courseName;
    private int creditHours;
    private String assignedFacultyId;
    private String department;

    public Course(String courseCode, String courseName, int creditHours, String assignedFacultyId, String department) {
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.creditHours = creditHours;
        this.assignedFacultyId = assignedFacultyId;
        this.department = department;
    }

    @Override
    public String getDetails() {
        return String.format("Course[%s] %s | CH: %d | Faculty: %s | Dept: %s",
                courseCode, courseName, creditHours, assignedFacultyId, department);
    }

    @Override
    public void displayInfo() {
        System.out.println(getDetails());
    }

    @Override
    public void save() {
        // Save course record to file
        FileManager.saveRecord(FILE, toFileString());
    }

    @Override
    public boolean delete() {
        // Delete course using course code
        return FileManager.deleteRecord(FILE, courseCode);
    }

    // Convert object into file format
    public String toFileString() {
        return String.join("|", courseCode, courseName, String.valueOf(creditHours), assignedFacultyId, department);
    }

    // Create Course object from file record
    public static Course fromFileString(String line) {
        String[] p = line.split("\\|");
        if (p.length < 5) throw new IllegalArgumentException("Invalid course record: " + line);
        return new Course(p[0], p[1], Integer.parseInt(p[2]), p[3], p[4]);
    }

    public String getCourseCode() { return courseCode; }
    public String getCourseName() { return courseName; }
    public int getCreditHours() { return creditHours; }
    public String getAssignedFacultyId() { return assignedFacultyId; }
    public String getDepartment() { return department; }
}