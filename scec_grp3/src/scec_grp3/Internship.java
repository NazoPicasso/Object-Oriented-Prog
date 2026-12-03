package scec_grp3;

import java.util.ArrayList;
import java.util.Date;

public class Internship {
    private String internshipId;
    private String title;
    private String description;
    private InternshipLevel level;
    private String preferredMajor;
    private Date appOpenDate;
    private Date appCloseDate;
    private InternshipStatus status;
    private String companyName;
    private CompanyRep repInCharge;
    private int numOfSlots;
    private ArrayList<InternshipApplication> applications;
    private boolean visibility;
    

    public Internship(String internshipId, String title, String description, InternshipLevel level,
                     String preferredMajor, Date appOpenDate, Date appCloseDate,
                     String companyName, CompanyRep repInCharge, int numOfSlots) {
    	this.internshipId = internshipId;
        this.title = title;
        this.description = description;
        this.level = level;
        this.preferredMajor = preferredMajor;
        this.appOpenDate = appOpenDate;
        this.appCloseDate = appCloseDate;
        this.status = InternshipStatus.Pending;
        this.companyName = companyName;
        this.repInCharge = repInCharge;
        this.numOfSlots = numOfSlots;
        this.applications = new ArrayList<>();
        this.visibility = false;
    }

    public String getInternshipId() {
        return internshipId;
    }
    public String getTitle() {
        return title;
    }
    public String getDescription() {
        return description;
    }
    public InternshipLevel getLevel() {
        return level;
    }
    public String getPreferredMajor() {
        return preferredMajor;
    }
    public Date getAppOpenDate() {
        return appOpenDate;
    }
    public Date getAppCloseDate() {
        return appCloseDate;
    }
    public InternshipStatus getStatus() {
        return status;
    }
    public String getCompanyName() {
        return companyName;
    }
    public CompanyRep getRepInCharge() {
        return repInCharge;
    }
    public int getNumOfSlots() {
        return numOfSlots;
    }
    public ArrayList<InternshipApplication> getApplications() {
        return applications;
    }
    public boolean isVisibility() {
        return visibility;
    }


    public void addApplication(InternshipApplication application) {
        this.applications.add(application);
    }
    
    //add setStatus and toggleVisibility
    public void setStatus(InternshipStatus status) { 
    	this.status = status; 
    }

    public void setVisibility(boolean visibility) {
        this.visibility = visibility;
    }
}
