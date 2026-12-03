package scec_grp3;

public abstract class User {
    protected String userId;
    protected String name;
    protected String password;
    protected Role role;
    
    private InternshipFilter internshipFilter = new InternshipFilter();


    public User(String userId, String name, String password, Role role) {
        this.userId = userId;
        this.name = name;
        this.password = password;
        this.role = role;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public Role getRole() {
        return role;
    }
    
    public InternshipFilter getInternshipFilter() { 
    	return internshipFilter; 
	}

    public boolean checkPassword(String password) {
        if (this.password == null) return false; //null handling
        return this.password.equals(password);
    }

    public void changePassword(String password) {
        this.password = password;
    }
}
