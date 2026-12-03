package scec_grp3;

public class Staff extends User {
	private String staffDept;
	
    public Staff(String userId, String name, String password, String staffDept) {
        super(userId, name, password, Role.Staff);
        this.staffDept = staffDept;
    }
    
    public String getStaffDept() {
        return staffDept;
    }
}
