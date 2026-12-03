package scec_grp3;

public class InternshipApplication {
	private Student student;
	private Internship internship;
    public ApplicationStatus status;

    public InternshipApplication(Student student, Internship internship) {
        this.student = student;
        this.internship = internship;
        this.status = ApplicationStatus.Pending;
    }
    
    public Student getStudent() {
        return student;
    }
    
    public Internship getInternship() {
        return internship;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

}
