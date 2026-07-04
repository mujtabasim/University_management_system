package models;

import filehandling.FileManager;
import interfaces.Manageable;

// Represents a student in the system
public class Student extends Person implements Manageable {
    private static final String FILE = "data/students.txt";

    private String rollNo;
    private double cgpa;
    private int semester;
    private String programType;
    private String department;

    public Student(String id, String name, String email, String phone,
                   String rollNo, double cgpa, int semester, String programType, String department) {
        super(id, name, email, phone);
        this.rollNo = rollNo;
        this.cgpa = cgpa;
        this.semester = semester;
        this.programType = programType;
        this.department = department;
    }

    @Override
    public String getDetails() {
        return String.format("Student[%s] %s | Roll: %s | CGPA: %.2f | Sem: %d | %s | Dept: %s",
                getId(), getName(), rollNo, cgpa, semester, programType, department);
    }

    @Override
    public void displayInfo() {
        System.out.println(getDetails());
    }

    @Override
    public void save() {
        // Save student record to file
        FileManager.saveRecord(FILE, toFileString());
    }

    @Override
    public boolean delete() {
        // Delete student record using ID
        return FileManager.deleteRecord(FILE, getId());
    }

    // Convert object into file format
    public String toFileString() {
        return String.join("|",
                getId(), getName(), getEmail(), getPhone(),
                rollNo, String.valueOf(cgpa), String.valueOf(semester), programType, department);
    }

    // Create Student object from file record
    public static Student fromFileString(String line) {
        String[] p = line.split("\\|");
        if (p.length < 9) {
            throw new IllegalArgumentException("Invalid student record: " + line);
        }
        return new Student(
                p[0], p[1], p[2], p[3], p[4],
                Double.parseDouble(p[5]), Integer.parseInt(p[6]), p[7], p[8]
        );
    }

    public String getRollNo() {
        return rollNo;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public double getCgpa() {
        return cgpa;
    }

    public void setCgpa(double cgpa) {
        this.cgpa = cgpa;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public String getProgramType() {
        return programType;
    }

    public void setProgramType(String programType) {
        this.programType = programType;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }
}