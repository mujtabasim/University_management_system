package models;

// Represents an undergraduate student
public class UndergraduateStudent extends Student {
    private String program;
    private int year;

    public UndergraduateStudent(String id, String name, String email, String phone,
                                String rollNo, double cgpa, int semester, String department,
                                String program, int year) {
        super(id, name, email, phone, rollNo, cgpa, semester, "Undergraduate", department);
        this.program = program;
        this.year = year;
    }

    @Override
    public String getDetails() {
        return super.getDetails() + String.format(" | Program: %s | Year: %d", program, year);
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }
}