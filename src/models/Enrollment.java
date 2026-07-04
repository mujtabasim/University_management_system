package models;

import filehandling.FileManager;
import interfaces.Manageable;

import java.time.LocalDate;

// Represents a student's enrollment in a course
public class Enrollment implements Manageable {
    private static final String FILE = "data/enrollments.txt";

    private String enrollmentId;
    private Student student;
    private Course course;
    private double grade;
    private String letterGrade;
    private LocalDate enrollDate;
    private String status;

    public Enrollment(String enrollmentId, Student student, Course course, double grade, LocalDate enrollDate, String status) {
        this.enrollmentId = enrollmentId;
        this.student = student;
        this.course = course;
        this.grade = grade;
        this.letterGrade = toLetterGrade(grade);
        this.enrollDate = enrollDate;
        this.status = status;
    }

    // Convert GPA value to a letter grade
    private String toLetterGrade(double value) {
        if (value >= 3.7) return "A-";
        if (value >= 3.3) return "B+";
        if (value >= 3.0) return "B";
        if (value >= 2.5) return "C+";
        if (value >= 2.0) return "C";
        if (value >= 1.0) return "D";
        return "F";
    }

    @Override
    public String getDetails() {
        return String.format("Enrollment[%s] %s -> %s | Grade: %.2f (%s) | %s | %s",
                enrollmentId, student.getId(), course.getCourseCode(), grade, letterGrade, enrollDate, status);
    }

    @Override
    public void displayInfo() {
        System.out.println(getDetails());
    }

    @Override
    public void save() {
        // Save enrollment record to file
        FileManager.saveRecord(FILE, toFileString());
    }

    @Override
    public boolean delete() {
        // Delete enrollment using enrollment ID
        return FileManager.deleteRecord(FILE, enrollmentId);
    }

    // Convert object into file format
    public String toFileString() {
        return String.join("|",
                enrollmentId,
                student.getId(),
                course.getCourseCode(),
                String.valueOf(grade),
                letterGrade,
                enrollDate.toString(),
                status);
    }

    // Create Enrollment object from a file record
    public static Enrollment fromFileString(String line, Student student, Course course) {
        String[] p = line.split("\\|");
        if (p.length < 7) throw new IllegalArgumentException("Invalid enrollment record: " + line);

        Enrollment e = new Enrollment(
                p[0],
                student,
                course,
                Double.parseDouble(p[3]),
                LocalDate.parse(p[5]),
                p[6]
        );

        e.letterGrade = p[4];
        return e;
    }

    public String getEnrollmentId() {
        return enrollmentId;
    }

    public Student getStudent() {
        return student;
    }

    public Course getCourse() {
        return course;
    }

    public double getGrade() {
        return grade;
    }

    public String getLetterGrade() {
        return letterGrade;
    }

    public LocalDate getEnrollDate() {
        return enrollDate;
    }

    public String getStatus() {
        return status;
    }
}