package scec_grp3;

import java.util.ArrayList;

public class Student extends User {
    private int yos; // year of study
    private String major;
    private boolean visibility = true; // default to true
    private ArrayList<InternshipApplication> applications;

    public Student(String userId, String name, String password, int yos, String major) {
        super(userId, name, password, Role.Student);
        this.yos = yos;
        this.major = major;
        this.applications = new ArrayList<>();
    }
    public int getYos() {
        return yos;
    }
    public String getMajor() {
        return major;
    }
    public boolean getVisibility() {
        return visibility;
    }
    public ArrayList<InternshipApplication> getApplications() {
        return applications;
    }

    public void setVisibility(boolean visibility) {
        this.visibility = visibility;
    }
}
