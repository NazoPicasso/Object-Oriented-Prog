package scec_grp3;

public class CompanyRep extends User {
    private String companyName;
    private String department;
    private String position;
    private boolean approved;	// add approved 

    public CompanyRep(String userId, String name, String password, String companyName, String department, String position) {
        super(userId, name, password, Role.CompanyRep);
        this.companyName = companyName;
        this.department = department;
        this.position = position;
        this.approved = false;
    }
    
    public String getCompanyName() { 
    	return companyName; 
    }
    public String getDepartment() { 
    	return department; 
    }
    public String getPosition() { 
    	return position; 
    }
    public boolean isApproved() { 
    	return approved; 
    }
    public void setApproved(boolean approved) { 
    	this.approved = approved; 
    }

}