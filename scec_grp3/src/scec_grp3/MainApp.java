package scec_grp3;

import java.io.*;
import java.text.*;
import java.util.*;

public class MainApp {
    private static User activeUser = null;
    private static ArrayList<User> userList = new ArrayList<>();
    private static ArrayList<Internship> internshipList = new ArrayList<>();
    private static ArrayList<User> registrationList = new ArrayList<>();
    private static ArrayList<InternshipApplication> withdrawalList = new ArrayList<>();

    public static void main(String[] args) {
        registerStudents("src/scec_grp3/sample_student_list.csv");
        registerStaff("src/scec_grp3/sample_staff_list.csv");
        mainMenu();
    }
    
    // load registered students from the sample_student_list.csv
    public static void registerStudents(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            br.readLine(); // skip header row
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                if (d.length >= 5) {
                    String id = d[0].trim();
                    String name = d[1].trim();
                    String major = d[2].trim();
                    int year = Integer.parseInt(d[3].trim());
                    Student s = new Student(id, name, "password", year, major);
                    userList.add(s);
                }
            }
            System.out.println("Students loaded.");
        } catch (Exception e) {
            System.out.println("Error reading student file: " + e.getMessage());
        }
    }
    
    // load registered students from the sample_staff_list.csv
    public static void registerStaff(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            br.readLine(); // skip header row
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                if (d.length >= 5) {
                    String id = d[0].trim();
                    String name = d[1].trim();
                    String dept = d[3].trim();
                    Staff staff = new Staff(id, name, "password", dept);
                    userList.add(staff);
                }
            }
            System.out.println("Staff loaded.");
        } catch (Exception e) {
            System.out.println("Error reading staff file: " + e.getMessage());
        }
    }

    // entry point menu
    private static void mainMenu() {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n===== Internship Placement System =====");
            System.out.println("1. Login");
            System.out.println("2. Register Company Representative");
            System.out.println("0. Exit");
            System.out.print("Choice: ");
            
            String input = sc.nextLine().trim();
            int choice;

            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter 1, 2, or 0.");
                continue;
            }

            switch (choice) {
                case 1 -> loginMenu(sc);
                case 2 -> registerCompanyRep(sc);
                case 0 -> {
                    System.out.println("Exiting system...");
                    sc.close();
                    return;
                }
                default -> System.out.println("Invalid input! Please enter 1, 2, or 0.");
            }
        }
    }

    // login
    private static void loginMenu(Scanner sc) {
        System.out.print("Enter User ID: ");
        String id = sc.nextLine();
        System.out.print("Enter Password: ");
        String pw = sc.nextLine();

        for (User u : userList) {
            if (u.getUserId().equalsIgnoreCase(id) && u.checkPassword(pw)) {
                activeUser = u;
                if (u instanceof CompanyRep && !((CompanyRep) u).isApproved()) {
                    System.out.println("Account pending approval by staff.");
                    return;
                }
                System.out.println("Login successful. Welcome " + u.getRole() + ": " + u.getName());
                switch (u.getRole()) {
                    case Student -> studentMenu(sc, (Student) u);
                    case CompanyRep -> companyMenu(sc, (CompanyRep) u);
                    case Staff -> staffMenu(sc, (Staff) u);
                }
                return;
            }
        }
        System.out.println("Invalid credentials.");
    }
    
    // logout
    private static void logout() {
        System.out.println("Logged out: " + activeUser.getName());
        activeUser = null;
    }

    // company rep registration
    private static void registerCompanyRep(Scanner sc) {
        System.out.print("Enter ID (email): ");
        String id = sc.nextLine();
        System.out.print("Name: ");
        String name = sc.nextLine();
        System.out.print("Company: ");
        String company = sc.nextLine();
        System.out.print("Department: ");
        String dept = sc.nextLine();
        System.out.print("Position: ");
        String pos = sc.nextLine();

        CompanyRep rep = new CompanyRep(id, name, "password", company, dept, pos);
        registrationList.add(rep);
        System.out.println("Registration submitted. Wait for staff approval.");
    }

    // ===== Student Menu =====
    private static void studentMenu(Scanner sc, Student s) {
        while (true) {
            System.out.println("\n===== Student Menu =====");
            System.out.println("1. View All Available Internships");
            System.out.println("2. Apply for Internship");
            System.out.println("3. View Applied Internships");
            System.out.println("4. Accept Offer");
            System.out.println("5. Request Withdrawal of Internship Application");
            System.out.println("6. Set Filters for Viewing Available Internships");
            System.out.println("7. Change Password");
            System.out.println("8. Logout");

        
            System.out.print("Choice: ");
            try {
                int ch = sc.nextInt();
                sc.nextLine(); // consume newline

                switch (ch) {
                    case 1 -> displayInternships(s);
                    case 2 -> applyForInternship(sc, s);
                    case 3 -> viewAppliedInternships(s);
                    case 4 -> acceptInternshipPlacement(sc, s);
                    case 5 -> requestWithdrawal(sc, s);
                    case 6 -> setInternshipFilter(sc, s);
                    case 7 -> changePassword(sc);
                    case 8 -> { logout(); return; }
                    default -> System.out.println("Invalid choice. Please enter a number between 1 and 8.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                sc.nextLine();
            } catch (Exception e) {
                System.out.println("An unexpected error occurred: " + e.getMessage());
                sc.nextLine();
            }
        }
    }

    //display available internships for student (approved internships, visible internships, open period, open slots, by major, by yos)
    private static ArrayList<Internship> displayInternships(Student s) {
        System.out.println("=== Available Internships ===");
        ArrayList<Internship> filtered = new ArrayList<>();
        boolean found = false;
        Date now = new Date();
        int index = 1; // display numbering for each internship (not internship id)
        
        InternshipFilter f = s.getInternshipFilter();

        for (Internship i : internshipList) {
            // Only show Approved internships
            if (i.getStatus() != InternshipStatus.Approved) continue;

            // Only show visible internships
            if (!i.isVisibility()) continue;

            // Only show internships within open period
            if (now.before(i.getAppOpenDate()) || now.after(i.getAppCloseDate())) continue;

            // Only show internships with open slots
            if (i.getNumOfSlots() <= 0) continue;

            // Filter by student's major
            if (!i.getPreferredMajor().equalsIgnoreCase(s.getMajor())) continue;

            // Filter by student's year of study
            if (s.getYos() <= 2 && i.getLevel() != InternshipLevel.Basic) continue;
            
            // filters set by user
            // Filter by level (will only apply if y3 or above student set one)
            if (f.level != null && i.getLevel() != f.level) continue;

            // Filter by company name (if user entered one)
            if (!f.companyName.isEmpty() && !i.getCompanyName().equalsIgnoreCase(f.companyName)) continue;

            // Filter by application close date (only if set)
            if (f.closeDate != null && i.getAppCloseDate().after(f.closeDate)) continue;
            
            filtered.add(i);
        }
        
        // Sort alphabetically by title
        filtered.sort((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));

        for (Internship i : filtered) {
            found = true;
            System.out.printf("%d. Internship ID: %s%n", index++, i.getInternshipId());
            System.out.println("   Title: " + i.getTitle());
            System.out.println("   Description: " + i.getDescription());
            System.out.println("   Level: " + i.getLevel());
            System.out.println("   Application Opening Date: " + new SimpleDateFormat("yyyy-MM-dd").format(i.getAppOpenDate()));
            System.out.println("   Application Closing Date: " + new SimpleDateFormat("yyyy-MM-dd").format(i.getAppCloseDate()));
            System.out.println("   Company Name: " + i.getCompanyName());
            System.out.println();
        }

        if (!found) {
            System.out.println("There are no available internships that match your profile.");
        }

        return filtered;
    }
    
    // apply for internship (Student)
    private static void applyForInternship(Scanner sc, Student s) {
        ArrayList<Internship> available = displayInternships(s);

        if (available.isEmpty()) {
            return; // No internships to apply for
        }

        // check if the student has already accepted an internship
        for (Internship i : internshipList) {
            for (InternshipApplication app : i.getApplications()) {
                if (app.getStudent().equals(s) && app.getStatus() == ApplicationStatus.Accepted) {
                    System.out.println("You have already accepted the internship placement: " 
                                       + app.getInternship().getTitle() + ". You cannot apply for more internships.");
                    return;
                }
            }
        }

        // check how many internships this student has already applied for (max 3)
        int appliedCount = 0;
        for (Internship i : internshipList) {
            for (InternshipApplication app : i.getApplications()) {
                if (app.getStudent().equals(s)) {
                    // only count active applications (Pending, Successful, or Accepted)
                    if (app.getStatus() == ApplicationStatus.Pending ||
                        app.getStatus() == ApplicationStatus.Successful ||
                        app.getStatus() == ApplicationStatus.Accepted) {
                        appliedCount++;
                    }
                }
            }
        }

        // prevent application if student already has 3 active applications
        if (appliedCount >= 3) {
            System.out.println("You have already applied for 3 internships. Withdraw from one before applying again.");
            return;
        }

        System.out.println("0. Exit");
        System.out.print("Enter Internship ID to apply (eg. I1): ");
        String input = sc.nextLine().trim();
        if (input.equals("0")) return;

        Internship selected = null;
        for (Internship i : available) {
            if (i.getInternshipId().equalsIgnoreCase(input)) {
                selected = i;
                break;
            }
        }

        if (selected == null) {
            System.out.println("Invalid Internship ID entered.");
            return;
        }

        // check if student already applied to this internship
        for (InternshipApplication app : selected.getApplications()) {
            if (app.getStudent().equals(s)) {
                System.out.println("You have already applied for this internship.");
                return;
            }
        }

        // create and add application
        InternshipApplication newApp = new InternshipApplication(s, selected);
        selected.addApplication(newApp);

        System.out.println("Application submitted successfully for " + selected.getTitle() + ".");
    }

    // student views all internships they applied for (visibility doesn't matter)
    private static void viewAppliedInternships(Student s) {
        System.out.println("\n=== Applied Internships ===");
        ArrayList<InternshipApplication> stuApps = new ArrayList<>();

        // Collect applications
        for (Internship i : internshipList) {
            for (InternshipApplication app : i.getApplications()) {
                if (app.getStudent().equals(s)) {
                	stuApps.add(app);
                }
            }
        }

        if (stuApps.isEmpty()) {
            System.out.println("You have not applied for any internships.");
            return;
        }

        for (int i = 0; i < stuApps.size(); i++) {
            InternshipApplication app = stuApps.get(i);
            Internship intern = app.getInternship();

            // Calculate slots left
            long acceptedCount = intern.getApplications().stream()
                                      .filter(a -> a.getStatus() == ApplicationStatus.Accepted)
                                      .count();
            long slotsLeft = intern.getNumOfSlots() - acceptedCount;

            System.out.printf("%d. Internship ID: %s\n", i + 1, intern.getInternshipId());
            System.out.println("   Title: " + intern.getTitle());
            System.out.println("   Company: " + intern.getCompanyName());
            System.out.println("   Application Status: " + app.getStatus());
            System.out.println("   Slots Left: " + slotsLeft);

            System.out.println();
        }
    }

    // accept internship placement
    private static void acceptInternshipPlacement(Scanner sc, Student s) {
        ArrayList<InternshipApplication> successfulApps = new ArrayList<>();
        InternshipApplication acceptedApp = null;

        // check if student has already accepted a placement
        for (Internship i : internshipList) {
            for (InternshipApplication app : i.getApplications()) {
                if (app.getStudent().equals(s)) {
                    if (app.getStatus() == ApplicationStatus.Accepted) {
                        acceptedApp = app;
                        break;
                    } else if (app.getStatus() == ApplicationStatus.Successful) {
                        successfulApps.add(app);
                    }
                }
            }
            if (acceptedApp != null) break;
        }
        
        // student has already accepted an internship placement
        if (acceptedApp != null) {
            System.out.println("You have already accepted the internship placement: " 
                               + acceptedApp.getInternship().getTitle());
            return;
        }
        
        // filter to only include successful applications for Approved internships
        ArrayList<InternshipApplication> approvedSuccessfulApps = new ArrayList<>();
        for (InternshipApplication app : successfulApps) {
            Internship intern = app.getInternship();
            if (intern.getStatus() == InternshipStatus.Approved) {
                approvedSuccessfulApps.add(app);
            }
        }

        if (approvedSuccessfulApps.isEmpty()) {
            System.out.println("There are no internship placements available for you to accept.");
            return;
        }

        // display successful applications with full details
        System.out.println("\n=== Successful Internship Applications ===");
        for (int i = 0; i < approvedSuccessfulApps.size(); i++) {
            InternshipApplication app = approvedSuccessfulApps.get(i);
            Internship intern = app.getInternship();

            System.out.printf("%d. Internship Title: %s%n", i + 1, intern.getTitle());
            System.out.println("   Description: " + intern.getDescription());
            System.out.println("   Level: " + intern.getLevel());
            System.out.println("   Preferred Major: " + intern.getPreferredMajor());
            System.out.println("   Your Application Status: " + app.getStatus());
            System.out.println("   Company Name: " + intern.getCompanyName());
            System.out.println("   Company Representative in Charge: " + intern.getRepInCharge().getName());
            System.out.println();
        }
        System.out.println("0. Exit");

        System.out.print("Select an internship to accept: ");
        String input = sc.nextLine().trim();

        int choice;
        try {
            choice = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
            return;
        }

        if (choice == 0) return;
        if (choice < 1 || choice > approvedSuccessfulApps.size()) {
            System.out.println("Invalid selection.");
            return;
        }

        // accept selected internship
        InternshipApplication selectedApp = approvedSuccessfulApps.get(choice - 1);
        selectedApp.setStatus(ApplicationStatus.Accepted);
        System.out.println("You have accepted the internship: " + selectedApp.getInternship().getTitle());

        // update internship slot count and set to Filled if full
        Internship intern = selectedApp.getInternship();
        long acceptedCount = intern.getApplications().stream()
                .filter(a -> a.getStatus() == ApplicationStatus.Accepted)
                .count();

        if (acceptedCount >= intern.getNumOfSlots()) {
            intern.setStatus(InternshipStatus.Filled);
            System.out.println("All available slots have been filled for " + intern.getTitle() + ".");
        }

        // withdraw ALL other applications (pending, successful, etc.)
        for (Internship i : internshipList) {
            for (InternshipApplication app : i.getApplications()) {
                if (app.getStudent().equals(s) && app != selectedApp) {
                    app.setStatus(ApplicationStatus.Withdrawn);
                }
            }
        }
    }
    
    // ===== Company Representative Menu =====
    private static void companyMenu(Scanner sc, CompanyRep rep) {
        // company rep account is not approved
        if (!rep.isApproved()) {
            System.out.println("Account pending approval by staff.");
            return;
        }

        // company rep account is approved
        while (true) {
            System.out.println("\n===== Company Representative Menu =====");
            System.out.println("1. Create Internship");
            System.out.println("2. View Created Internships");
            System.out.println("3. Toggle Internship Visibility");
            System.out.println("4. Review Student Internship Applications");
            System.out.println("5. View All Posted Internship Opportunities"); // can view other reps internship opps as long as it's approved by staff
            System.out.println("6. Set Filter to View Internship Opportunities");
            System.out.println("7. Change Password");         
            System.out.println("8. Logout");
            System.out.print("Choice: ");

            try {
                int ch = sc.nextInt();
                sc.nextLine();
                switch (ch) {
                    case 1 -> createInternship(sc, rep);
                    case 2 -> displayRepInternships(rep);
                    case 3 -> toggleVisibility(sc, rep);
                    case 4 -> reviewInternshipApplications(sc, rep);
                    case 5 -> viewAllInternships(rep);
                    case 6 -> setInternshipFilter(sc, rep);
                    case 7 -> changePassword(sc);              
                    case 8 -> { logout(); return; }
                    default -> System.out.println("Invalid choice. Please enter a number between 1 and 8.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                sc.nextLine();
            } catch (Exception e) {
                System.out.println("An unexpected error occurred: " + e.getMessage());
                sc.nextLine(); 
            }
        }
    }
      
    private static void createInternship(Scanner sc, CompanyRep rep) {
	    // count internships created by this rep -> ensure max 5
	    long count = internshipList.stream()
	                               .filter(i -> i.getRepInCharge().equals(rep))
	                               .count();
	    if (count >= 5) {
	        System.out.println("Only a maximum of 5 internships can be created.");
	        return;
	    }

	    try {
	        System.out.print("Title: ");
	        String title = sc.nextLine();
	        System.out.print("Description: ");
	        String desc = sc.nextLine();
	        System.out.print("Level (Basic/Intermediate/Advanced): ");
	        InternshipLevel level = InternshipLevel.valueOf(sc.nextLine().trim());
	        System.out.print("Preferred Major: ");
	        String major = sc.nextLine();
	        System.out.print("Application Open Date (yyyy-MM-dd): ");
	        Date open = new SimpleDateFormat("yyyy-MM-dd").parse(sc.nextLine());      
	        System.out.print("Application Close Date (yyyy-MM-dd): ");
	        Date close = new SimpleDateFormat("yyyy-MM-dd").parse(sc.nextLine());
	        
	        if (title.isEmpty()) {
	            System.out.println("Title cannot be empty.");
	            return;
	        }
	        
	        if (desc.isEmpty()) {
	            System.out.println("Description cannot be empty.");
	            return;
	        }
	        
	        if (major.isEmpty()) {
	            System.out.println("Preferred Major cannot be empty.");
	            return;
	        }	        
	        
	        // application close date must be aft open date
	        if (close.before(open)) {
	            System.out.println("Application close date cannot be before the open date.");
	            return;
	        }
	        Date now = new Date();
	        if (close.before(now)) {
	            System.out.println("Application close date cannot be in the past.");
	            return;
	        }
	        
	        System.out.print("Number of Slots (1-10): ");
	        int slots = sc.nextInt();
	        sc.nextLine();
	        
	        // check slots
	        if (slots < 1 || slots > 10) {
	            System.out.println("Number of slots must be between 1 and 10.");
	            return;
	        }

	        String id = "I" + (internshipList.size() + 1);
	        Internship intern = new Internship(id, title, desc, level, major, open, close, rep.getCompanyName(), rep, slots);
	        internshipList.add(intern);
	        System.out.println("Internship created. Pending staff approval.");
	        
	    } catch (IllegalArgumentException e) {
	        System.out.println("Invalid level. Must be Basic, Intermediate, or Advanced.");
	    } catch (ParseException e) {
	        System.out.println("Invalid date format.");
	    } catch (Exception e) {
	        System.out.println("Error creating internship: " + e.getMessage());
	    }
    }
      
	//display all internships by rep
    private static void displayRepInternships(CompanyRep rep) {
        System.out.println("\n=== My Created Internships ===");
        int count = 0;
        for (Internship i : internshipList) {
            if (i.getRepInCharge().equals(rep)) {
                count++;
                // Calculate slots left
                long slotsTaken = i.getApplications().stream()
                                   .filter(a -> a.getStatus() == ApplicationStatus.Accepted)
                                   .count();
                long slotsLeft = i.getNumOfSlots() - slotsTaken;

                System.out.printf("%d. Internship ID: %s\n", count, i.getInternshipId());
                System.out.println("   Title: " + i.getTitle());
                System.out.println("   Description: " + i.getDescription());
                System.out.println("   Level: " + i.getLevel());
                System.out.println("   Preferred Major: " + i.getPreferredMajor());
                System.out.println("   Application Opening Date: " + new SimpleDateFormat("yyyy-MM-dd").format(i.getAppOpenDate()));
                System.out.println("   Application Closing Date: " + new SimpleDateFormat("yyyy-MM-dd").format(i.getAppCloseDate()));
                System.out.println("   Status: " + i.getStatus());
                System.out.println("   Company Name: " + i.getCompanyName());
                System.out.println("   Representative in Charge: " + i.getRepInCharge().getName());
                System.out.println("   Number of Slots: " + i.getNumOfSlots());
                System.out.println("   Number of Slots Left: " + slotsLeft);
                System.out.println();
            }
        }
        if (count == 0) {
            System.out.println("You have not created any internships yet.");
        }
    }
      
	//toggle visibility of internships
	private static void toggleVisibility(Scanner sc, CompanyRep rep) {
	    // get all internships created by this rep
	    ArrayList<Internship> myInternships = new ArrayList<>();
	    for (Internship i : internshipList) {
	        if (i.getRepInCharge().equals(rep)) {
	            myInternships.add(i);
	        }
	    }
	
	    if (myInternships.isEmpty()) {
	        System.out.println("You have no internships to toggle visibility for.");
	        return;
	    }
	
	    System.out.println("\n=== Toggle Internship Visibility ===");
	    for (int i = 0; i < myInternships.size(); i++) {
	        Internship intern = myInternships.get(i);
	        System.out.printf("%d. %s | Currently Visible: %s\n", i + 1, intern.getTitle(), intern.isVisibility() ? "Yes" : "No");
	    }
	    System.out.println("0. Exit");
	    System.out.print("Select an internship to toggle visibility: ");
	
	    try {
	        int choice = Integer.parseInt(sc.nextLine().trim());
	        if (choice == 0) return;
	        if (choice < 1 || choice > myInternships.size()) {
	            System.out.println("Invalid selection.");
	            return;
	        }

	        Internship selected = myInternships.get(choice - 1);
	        selected.setVisibility(!selected.isVisibility());
	        System.out.println(selected.getTitle() + " visibility toggled to " + (selected.isVisibility() ? "Visible" : "Hidden") + ".");
	    } catch (NumberFormatException e) {
	        System.out.println("Invalid input. Please enter a number.");
	    } catch (Exception e) {
	        System.out.println("An unexpected error occurred: " + e.getMessage());
	    }
	}

	// review student's internship applications
	private static void reviewInternshipApplications(Scanner sc, CompanyRep rep) {
	    ArrayList<InternshipApplication> allApplications = new ArrayList<>();

	    // get all applications from internships belonging to this rep
	    for (Internship i : internshipList) {
	        if (i.getRepInCharge().equals(rep)) {
	            for (InternshipApplication app : i.getApplications()) {
	                // Withdrawn applications cannot be viewed by the rep
	                if (app.getStatus() == ApplicationStatus.Pending ||
	                    app.getStatus() == ApplicationStatus.Successful ||
	                    app.getStatus() == ApplicationStatus.Unsuccessful ||
	                    app.getStatus() == ApplicationStatus.Accepted) {
	                    allApplications.add(app);
	                }
	            }
	        }
	    }

	    if (allApplications.isEmpty()) {
	        System.out.println("No applications received yet.");
	        return;
	    }

	    System.out.println("\n=== Internship Applications ===");
	    for (int i = 0; i < allApplications.size(); i++) {
	        InternshipApplication app = allApplications.get(i);
	        Student s = app.getStudent();
	        Internship intern = app.getInternship();

	        System.out.printf("%d. Application Details\n", i + 1);
	        System.out.println("   Student Name: " + s.getName());
	        System.out.println("   Student Major: " + s.getMajor());
	        System.out.println("   Year of Study: " + s.getYos());
	        System.out.println("   Internship Title: " + intern.getTitle());
	        System.out.println("   Company: " + intern.getCompanyName());
	        System.out.println("   Application Status: " + app.getStatus());
	        System.out.println();
	    }

	    System.out.println("0. Exit");
	    System.out.print("Select an application to approve/reject: ");
	    try {
	        int choice = Integer.parseInt(sc.nextLine().trim());
	        if (choice == 0) return;
	        if (choice < 1 || choice > allApplications.size()) {
	            System.out.println("Invalid selection.");
	            return;
	        }

	        InternshipApplication selectedApp = allApplications.get(choice - 1);

	        if (selectedApp.getStatus() == ApplicationStatus.Accepted) {
	            System.out.println("This application has already been accepted. You cannot approve/reject it.");
	            return;
	        }

	        System.out.printf("Approve application for %s (%s)? (Y/N): ",
	                selectedApp.getStudent().getName(), selectedApp.getInternship().getTitle());
	        String decision = sc.nextLine().trim().toUpperCase();

	        if (decision.equals("Y")) {
	            selectedApp.setStatus(ApplicationStatus.Successful);
	            System.out.println("Application approved successfully.");
	        } else if (decision.equals("N")) {
	            selectedApp.setStatus(ApplicationStatus.Unsuccessful);
	            System.out.println("Application rejected.");
	        } else {
	            System.out.println("Invalid input. Try again.");
	        }
	    } catch (NumberFormatException e) {
	        System.out.println("Invalid input. Please enter a number.");
	    } catch (Exception e) {
	        System.out.println("An unexpected error occurred: " + e.getMessage());
	    }
	}
	
	// request withdrawal of internship application
	private static void requestWithdrawal(Scanner sc, Student s) {
	    ArrayList<InternshipApplication> studentApps = new ArrayList<>();

	    // get all applications (pending, successful, or accepted)
	    for (Internship i : internshipList) {
	        for (InternshipApplication app : i.getApplications()) {
	            if (app.getStudent().equals(s) &&
	                (app.getStatus() == ApplicationStatus.Pending || 
	                 app.getStatus() == ApplicationStatus.Successful ||
	                 app.getStatus() == ApplicationStatus.Accepted)) {
	                studentApps.add(app);
	            }
	        }
	    }

	    if (studentApps.isEmpty()) {
	        System.out.println("You have no applications eligible for withdrawal.");
	        return;
	    }

	    System.out.println("\n=== Applications Eligible for Withdrawal ===");
	    for (int i = 0; i < studentApps.size(); i++) {
	        InternshipApplication app = studentApps.get(i);
	        System.out.printf("%d. %s | Status: %s | Company: %s%n", i + 1,
	                app.getInternship().getTitle(), app.getStatus(), app.getInternship().getCompanyName());
	    }
	    System.out.println("0. Exit");
	    System.out.print("Select an application to request withdrawal: ");

	    try {
	        int choice = Integer.parseInt(sc.nextLine().trim());
	        if (choice == 0) return;
	        if (choice < 1 || choice > studentApps.size()) {
	            System.out.println("Invalid selection.");
	            return;
	        }

	        InternshipApplication selectedApp = studentApps.get(choice - 1);

	        if (!withdrawalList.contains(selectedApp)) {
	            withdrawalList.add(selectedApp);
	            System.out.println("Withdrawal request submitted for " + selectedApp.getInternship().getTitle() + ".");
	        } else {
	            System.out.println("You have already submitted a withdrawal request for this application.");
	        }
	    } catch (NumberFormatException e) {
	        System.out.println("Invalid input. Please enter a number.");
	    } catch (Exception e) {
	        System.out.println("An unexpected error occurred: " + e.getMessage());
	    }
	}
	
	// allows the rep to view all approved internships posted by all reps
	private static ArrayList<Internship> viewAllInternships(CompanyRep rep) {
	    System.out.println("\n=== All Posted Internship Opportunities ===");
	    ArrayList<Internship> filtered = new ArrayList<>();
	    boolean found = false;
	    InternshipFilter f = rep.getInternshipFilter();
	    int index = 1;

	    for (Internship i : internshipList) {
	        // only show internships if status is Approved or Filled
	        if (i.getStatus() != InternshipStatus.Approved && i.getStatus() != InternshipStatus.Filled) {
	            continue;
	        }

	        // Filter by level
	        if (f.level != null && i.getLevel() != f.level) continue;

	        // Filter by preferred major
	        if (!f.preferredMajor.isEmpty() && !i.getPreferredMajor().equalsIgnoreCase(f.preferredMajor)) continue;

	        // Filter by open date
	        if (f.openDate != null && i.getAppOpenDate().before(f.openDate)) continue;

	        // Filter by close date
	        if (f.closeDate != null && i.getAppCloseDate().after(f.closeDate)) continue;

	        // Filter by company name
	        if (!f.companyName.isEmpty() && !i.getCompanyName().equalsIgnoreCase(f.companyName)) continue;

	        // Filter by status if company rep specifically selected a status
	        if (f.status != null && i.getStatus() != f.status) continue;

	        filtered.add(i);
	    }

	    // sort alphabetically by title
	    filtered.sort((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));

	    for (Internship i : filtered) {
	        found = true;
	        System.out.printf("%d. Internship ID: %s%n", index++, i.getInternshipId());
	        System.out.println("   Title: " + i.getTitle());
	        System.out.println("   Description: " + i.getDescription());
	        System.out.println("   Level: " + i.getLevel());
	        System.out.println("   Preferred Major: " + i.getPreferredMajor());
	        System.out.println("   Status: " + i.getStatus());
	        System.out.println("   Application Opening Date: " + new SimpleDateFormat("yyyy-MM-dd").format(i.getAppOpenDate()));
	        System.out.println("   Application Closing Date: " + new SimpleDateFormat("yyyy-MM-dd").format(i.getAppCloseDate()));
	        System.out.println("   Company Name: " + i.getCompanyName());
	        System.out.println();
	    }

	    if (!found) {
	        System.out.println("No internships match the current filter.");
	    }

	    return filtered;
	}

	
    // ===== Career Center Staff Menu =====
	private static void staffMenu(Scanner sc, Staff staff) {
	    while (true) {
	        System.out.println("\n===== Career Center Staff Menu =====");
	        System.out.println("1. Approve Company Representatives");
	        System.out.println("2. Approve Internships");
	        System.out.println("3. Review Student Application Withdrawals");
	        System.out.println("4. Change Password");
	        System.out.println("5. Generate Internship Reports");   
	        System.out.println("6. Logout");
	        System.out.print("Choice: ");

	        try {
	            int ch = sc.nextInt();
	            sc.nextLine(); // consume newline

	            switch (ch) {
	                case 1 -> approveCompanyReps(sc);
	                case 2 -> approveInternships(sc);
	                case 3 -> reviewWithdrawals(sc);
	                case 4 -> changePassword(sc);
	                case 5 -> generateInternshipReport(sc);
	                case 6 -> { logout(); return; }
	                default -> System.out.println("Invalid choice. Please enter a number between 1 and 6.");
	            }
	        } catch (InputMismatchException e) {
	            System.out.println("Invalid input. Please enter a number.");
	            sc.nextLine();
	        } catch (Exception e) {
	            System.out.println("An unexpected error occurred: " + e.getMessage());
	            sc.nextLine(); 
	        }
	    }
	}

    private static void approveCompanyReps(Scanner sc) {
        while (true) {
            // pending company reps list
            ArrayList<CompanyRep> pendingReps = new ArrayList<>();
            for (User u : registrationList) {
                if (u instanceof CompanyRep) {
                    pendingReps.add((CompanyRep) u);
                }
            }

            if (pendingReps.isEmpty()) {
                System.out.println("No pending company representatives to approve.");
                break;
            }

            System.out.println("\n=== Pending Company Representatives ===");
            for (int i = 0; i < pendingReps.size(); i++) {
                CompanyRep rep = pendingReps.get(i);
                System.out.printf("%d. %s (%s, %s - %s)\n", i + 1, rep.getName(),
                        rep.getCompanyName(), rep.getDepartment(), rep.getPosition());
            }
            System.out.println("0. Exit");
            System.out.print("Select a representative to approve/reject: ");
            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            if (choice == 0) break;
            if (choice < 1 || choice > pendingReps.size()) {
                System.out.println("Invalid selection.");
                continue;
            }

            CompanyRep selectedRep = pendingReps.get(choice - 1);
            System.out.printf("Approve %s (%s)? (Y/N): ", selectedRep.getName(), selectedRep.getCompanyName());
            String decision = sc.nextLine().trim().toUpperCase();

            if (decision.equals("Y")) {
                selectedRep.setApproved(true);  // set rep as approved
                userList.add(selectedRep);
                registrationList.remove(selectedRep);
                System.out.println("Company Representative approved successfully.");
            } else if (decision.equals("N")) {
                registrationList.remove(selectedRep);
                System.out.println("Company Representative rejected.");
            } else {
                System.out.println("Invalid input. Try again.");
            }
        }
    }

    private static void approveInternships(Scanner sc) {
    	while (true) {
    		// Filter to display only pending internships
            ArrayList<Internship> pendingInternships = new ArrayList<>();
            for (Internship i : internshipList) {
                if (i.getStatus() == InternshipStatus.Pending) {
                    pendingInternships.add(i);
                }
            }

            if (pendingInternships.isEmpty()) {
                System.out.println("No pending internship opportunities to approve.");
                break;
            }

            System.out.println("\n=== Pending Internship Opportunities ===");
            for (int i = 0; i < pendingInternships.size(); i++) {
                Internship intern = pendingInternships.get(i);
                System.out.printf("%d. Internship ID: %s\n", i + 1, intern.getInternshipId());
                System.out.printf("   Title: %s\n", intern.getTitle());
                System.out.printf("   Description: %s\n", intern.getDescription());
                System.out.printf("   Level: %s\n", intern.getLevel());
                System.out.printf("   Preferred Major: %s\n", intern.getPreferredMajor());
                System.out.printf("   Application Open Date: %s\n", 
                    new SimpleDateFormat("yyyy-MM-dd").format(intern.getAppOpenDate()));
                System.out.printf("   Application Close Date: %s\n", 
                    new SimpleDateFormat("yyyy-MM-dd").format(intern.getAppCloseDate()));
                System.out.printf("   Status: %s\n", intern.getStatus());
                System.out.printf("   Company Name: %s\n", intern.getCompanyName());
                System.out.printf("   Representative in Charge: %s\n", intern.getRepInCharge().getName());
                System.out.printf("   Number of Slots: %d\n", intern.getNumOfSlots());
                System.out.println();
            }
            System.out.println("0. Exit");
            System.out.print("Select an internship to approve/reject: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            if (choice == 0) break;
            if (choice < 1 || choice > pendingInternships.size()) {
                System.out.println("Invalid selection.");
                continue;
            }

            Internship selectedIntern = pendingInternships.get(choice - 1);
            System.out.printf("Approve %s (%s)? (Y/N): ",
                    selectedIntern.getTitle(), selectedIntern.getCompanyName());
            String decision = sc.nextLine().trim().toUpperCase();

            if (decision.equals("Y")) {
                selectedIntern.setStatus(InternshipStatus.Approved);
                System.out.println("Internship approved successfully.");
            } else if (decision.equals("N")) {
                selectedIntern.setStatus(InternshipStatus.Rejected);
                System.out.println("Internship rejected.");
            } else {
                System.out.println("Invalid input. Try again.");
            }
        }
    }
    
 // career center staff reviews withdrawal requests
    private static void reviewWithdrawals(Scanner sc) {
        if (withdrawalList.isEmpty()) {
            System.out.println("No withdrawal requests at the moment.");
            return;
        }

        System.out.println("\n=== Pending Withdrawal Requests ===");
        for (int i = 0; i < withdrawalList.size(); i++) {
            InternshipApplication app = withdrawalList.get(i);
            Student s = app.getStudent();
            Internship intern = app.getInternship();
            System.out.printf("%d. Student: %s | Internship: %s | Company: %s | Status: %s%n",
                    i + 1, s.getName(), intern.getTitle(), intern.getCompanyName(), app.getStatus());
        }
        System.out.println("0. Exit");
        System.out.print("Select a request to approve/reject: ");

        int choice;
        try {
            choice = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
            return;
        }

        if (choice == 0) return;
        if (choice < 1 || choice > withdrawalList.size()) {
            System.out.println("Invalid selection.");
            return;
        }

        InternshipApplication selectedApp = withdrawalList.get(choice - 1);

        System.out.printf("Approve withdrawal request for %s (%s)? (Y/N): ",
                selectedApp.getStudent().getName(), selectedApp.getInternship().getTitle());
        String decision = sc.nextLine().trim().toUpperCase();

        if (decision.equals("Y")) {
            selectedApp.setStatus(ApplicationStatus.Withdrawn);
            System.out.println("Withdrawal approved.");
            withdrawalList.remove(selectedApp);

            Internship intern = selectedApp.getInternship();

            // count how many accepted applications remain
            long acceptedCount = intern.getApplications().stream()
                    .filter(a -> a.getStatus() == ApplicationStatus.Accepted)
                    .count();

            // if internship was previously filled but now has open slots, set back to Approved
            if (intern.getStatus() == InternshipStatus.Filled && acceptedCount < intern.getNumOfSlots()) {
                intern.setStatus(InternshipStatus.Approved);
                System.out.println("Internship " + intern.getTitle() + " now has available slots again and status set back to Approved.");
            }

        } else if (decision.equals("N")) {
            System.out.println("Withdrawal rejected.");
            withdrawalList.remove(selectedApp);
        } else {
            System.out.println("Invalid input.");
        }
    }
    
    // generate internship report -> display with filters
    private static void generateInternshipReport(Scanner sc) {
        System.out.println("\n=== Generate Internship Report ===");

        System.out.print("Filter by Level (Basic/Intermediate/Advanced, Enter to skip): ");
        String levelInput = sc.nextLine().trim();
        InternshipLevel levelFilter = null;
        if (!levelInput.isEmpty()) {
            try { levelFilter = InternshipLevel.valueOf(levelInput); } 
            catch (IllegalArgumentException e) { System.out.println("Invalid level. Skipping."); }
        }

        System.out.print("Filter by Preferred Major (Enter to skip): ");
        String majorFilter = sc.nextLine().trim();

        System.out.print("Filter by Application Open Date (yyyy-MM-dd, Enter to skip): ");
        String openDateInput = sc.nextLine().trim();
        Date openFilter = null;
        try { if (!openDateInput.isEmpty()) openFilter = new SimpleDateFormat("yyyy-MM-dd").parse(openDateInput); } catch (ParseException ignored) {}

        System.out.print("Filter by Application Close Date (yyyy-MM-dd, Enter to skip): ");
        String closeDateInput = sc.nextLine().trim();
        Date closeFilter = null;
        try { if (!closeDateInput.isEmpty()) closeFilter = new SimpleDateFormat("yyyy-MM-dd").parse(closeDateInput); } catch (ParseException ignored) {}

        System.out.print("Filter by Status (Pending/Approved/Rejected/Filled, Enter to skip): ");
        String statusInput = sc.nextLine().trim();
        InternshipStatus statusFilter = null;
        try { if (!statusInput.isEmpty()) statusFilter = InternshipStatus.valueOf(statusInput); } catch (IllegalArgumentException ignored) {}

        System.out.print("Filter by Company Name (Enter to skip): ");
        String companyFilter = sc.nextLine().trim();

        ArrayList<Internship> filtered = new ArrayList<>();
        for (Internship i : internshipList) {
            if (levelFilter != null && i.getLevel() != levelFilter) continue;
            if (!majorFilter.isEmpty() && !i.getPreferredMajor().equalsIgnoreCase(majorFilter)) continue;
            if (openFilter != null && i.getAppCloseDate().before(openFilter)) continue;	// filter to display internships that b4 close b4 this date
            if (closeFilter != null && i.getAppOpenDate().after(closeFilter)) continue; // filter to display internships that b4 open aft this date
            if (statusFilter != null && i.getStatus() != statusFilter) continue;
            if (!companyFilter.isEmpty() && !i.getCompanyName().equalsIgnoreCase(companyFilter)) continue;
            filtered.add(i);
        }

        // Sort alphabetically by company name
        filtered.sort(Comparator.comparing(Internship::getTitle, String.CASE_INSENSITIVE_ORDER));;

        if (filtered.isEmpty()) {
            System.out.println("No internships found with the given filters.");
            return;
        }

        System.out.println("\n=== Internship Report ===");
        for (Internship i : filtered) {
            System.out.println("Internship ID: " + i.getInternshipId());
            System.out.println("Title: " + i.getTitle());
            System.out.println("Description: " + i.getDescription());
            System.out.println("Level: " + i.getLevel());
            System.out.println("Preferred Major: " + i.getPreferredMajor());
            System.out.println("Application Opening Date: " + new SimpleDateFormat("yyyy-MM-dd").format(i.getAppOpenDate()));
            System.out.println("Application Closing Date: " + new SimpleDateFormat("yyyy-MM-dd").format(i.getAppCloseDate()));
            System.out.println("Status: " + i.getStatus());
            System.out.println("Company Name: " + i.getCompanyName());
            System.out.println("Representative in Charge: " + i.getRepInCharge().getName());
            System.out.println("Number of Slots: " + i.getNumOfSlots());
            System.out.println("----------------------------------------------------\n");
        }
    }
    
    // change password
    private static void changePassword(Scanner sc) {
        if (activeUser == null) {
            System.out.println("No user logged in.");
            return;
        }

        System.out.print("Enter current password: ");
        String current = sc.nextLine();

        if (!activeUser.checkPassword(current)) {
            System.out.println("Incorrect current password.");
            return;
        }

        System.out.print("Enter new password: ");
        String newPwd = sc.nextLine();
        System.out.print("Confirm new password: ");
        String confirm = sc.nextLine();

        if (!newPwd.equals(confirm)) {
            System.out.println("Passwords do not match. Try again.");
            return;
        }

        activeUser.changePassword(newPwd);
        System.out.println("Password changed successfully.");
    }
    
    //set filter function for users
    private static void setInternshipFilter(Scanner sc, User u) {
        InternshipFilter f = u.getInternshipFilter();

        System.out.println("\n=== Set Internship Filter ===");

        // STUDENT FILTER OPTIONS
        if (u instanceof Student s) {
            // Only y3 and above can filter by level
        	if (s.getYos() > 2) {
                System.out.print("Filter by Level (Basic/Intermediate/Advanced, Enter to skip): ");
                String lvlInput = sc.nextLine().trim();
                try {
                    f.level = lvlInput.isEmpty() ? null : InternshipLevel.valueOf(lvlInput);
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid level input. Filter ignored.");
                    f.level = null;
                }
            } else {
                f.level = null; // restrict y1/2 to Basic only
            }
         
            System.out.print("Filter by Application Close Date (yyyy-MM-dd, Enter to skip): ");
            String closeDateInput = sc.nextLine().trim();
            try {
                f.closeDate = closeDateInput.isEmpty()
                        ? null
                        : new SimpleDateFormat("yyyy-MM-dd").parse(closeDateInput);
            } catch (ParseException e) {
                System.out.println("Invalid date format. Filter ignored.");
                f.closeDate = null;
            }

            System.out.print("Filter by Company Name (Enter to skip): ");
            f.companyName = sc.nextLine().trim();

            System.out.println("Internship filter for Students updated.");
            return;
        }

        // COMPANY REP FILTER OPTIONS
        if (u instanceof CompanyRep) {
            System.out.print("Filter by Level (Basic/Intermediate/Advanced, Enter to skip): ");
            String lvlInput = sc.nextLine().trim();
            try {
                f.level = lvlInput.isEmpty() ? null : InternshipLevel.valueOf(lvlInput);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid level input. Filter ignored.");
                f.level = null;
            }

            System.out.print("Filter by Preferred Major (Enter to skip): ");
            f.preferredMajor = sc.nextLine().trim();

            System.out.print("Filter by Application Open Date (yyyy-MM-dd, Enter to skip): ");
            String openDateInput = sc.nextLine().trim();
            try {
                f.openDate = openDateInput.isEmpty()
                        ? null
                        : new SimpleDateFormat("yyyy-MM-dd").parse(openDateInput);
            } catch (ParseException e) {
                System.out.println("Invalid date format. Filter ignored.");
                f.openDate = null;
            }

            // Close Date
            System.out.print("Filter by Application Close Date (yyyy-MM-dd, Enter to skip): ");
            String closeDateInput = sc.nextLine().trim();
            try {
                f.closeDate = closeDateInput.isEmpty()
                        ? null
                        : new SimpleDateFormat("yyyy-MM-dd").parse(closeDateInput);
            } catch (ParseException e) {
                System.out.println("Invalid date format. Filter ignored.");
                f.closeDate = null;
            }

            // restrict status to only Approved or Filled
            System.out.print("Filter by Status (Approved/Filled, Enter to skip): ");
            String statusInput = sc.nextLine().trim();
            if (statusInput.equalsIgnoreCase("Approved") || statusInput.equalsIgnoreCase("Filled")) {
                f.status = InternshipStatus.valueOf(statusInput);
            } else if (!statusInput.isEmpty()) {
                System.out.println("Invalid status. Only Approved or Filled allowed.");
                f.status = null;
            } else {
                f.status = null;
            }


            System.out.print("Filter by Company Name (Enter to skip): ");
            f.companyName = sc.nextLine().trim();

            System.out.println("Internship filter for Company Representative View updated.");
            return;
        }
    }
}
