package models;

// Represents a postgraduate student
public class PostgraduateStudent extends Student {
    private String thesisTitle;
    private String supervisorName;

    public PostgraduateStudent(String id, String name, String email, String phone,
                               String rollNo, double cgpa, int semester, String department,
                               String thesisTitle, String supervisorName) {
        super(id, name, email, phone, rollNo, cgpa, semester, "Postgraduate", department);
        this.thesisTitle = thesisTitle;
        this.supervisorName = supervisorName;
    }

    @Override
    public String getDetails() {
        return super.getDetails() + String.format(" | Thesis: %s | Supervisor: %s", thesisTitle, supervisorName);
    }

    public String getThesisTitle() {
        return thesisTitle;
    }

    public void setThesisTitle(String thesisTitle) {
        this.thesisTitle = thesisTitle;
    }

    public String getSupervisorName() {
        return supervisorName;
    }

    public void setSupervisorName(String supervisorName) {
        this.supervisorName = supervisorName;
    }
}