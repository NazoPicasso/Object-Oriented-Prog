# Internship Placement System

A command-line Java application that manages the internship placement process between **students**, **company representatives**, and **Career Center staff**. Students browse and apply for internships, company representatives post and manage them, and staff approve listings and handle withdrawals.

Built as a group project (package `scec_grp3`).

## Features

### Students
- Log in and change password
- Browse available internships (with filters)
- Apply for internships (maximum of **3 active applications** at a time)
- View applied internships and their statuses
- Accept an internship offer
- Request withdrawal of an application

### Company Representatives
- Log in (account must first be approved by Career Center staff)
- Create internship listings
- View created internships
- Toggle internship visibility
- Approve or reject student applications
- Change password

### Career Center Staff
- Approve or reject company representative accounts
- Approve or reject internship listings
- Review student withdrawal requests
- Generate internship reports
- Change password

### Filtering
Internship lists can be filtered by:
- Level (Basic / Intermediate / Advanced)
- Preferred major
- Application open date and close date (`yyyy-MM-dd`)
- Status (Pending / Approved / Rejected / Filled)
- Company name

Press **Enter** to skip any filter.

## Project Structure

```
.
├── README.md
├── .gitignore
├── src/
│   └── scec_grp3/
│       ├── MainApp.java                # Entry point and menus
│       ├── User.java                   # Base user class
│       ├── Student.java
│       ├── Staff.java
│       ├── CompanyRep.java
│       ├── Internship.java
│       ├── InternshipApplication.java
│       ├── InternshipFilter.java
│       ├── InternshipLevel.java        # Enum: Basic, Intermediate, Advanced
│       ├── InternshipStatus.java       # Enum: Pending, Approved, Rejected, Filled
│       ├── ApplicationStatus.java      # Enum for application states
│       ├── Role.java                   # Enum for user roles
│       ├── sample_student_list.csv
│       ├── sample_staff_list.csv
│       └── sample_company_representative_list.csv
└── module-info.java
```

> **Note:** The program loads its CSV files from `src/scec_grp3/` (for example `src/scec_grp3/sample_student_list.csv`), so keep the CSVs in that folder or update the paths in `MainApp.java`.

## Sample Data

| File | Columns |
|------|---------|
| `sample_student_list.csv` | `StudentID, Name, Major, Year, Email` |
| `sample_staff_list.csv` | `StaffID, Name, Role, Department, Email` |
| `sample_company_representative_list.csv` | `CompanyRepID, Name, CompanyName, Department, Position, Email, Status` |

## Requirements

- Java Development Kit (JDK) 11 or later

## Getting Started

1. **Clone the repository**
   ```bash
   git clone https://github.com/YOUR-USERNAME/YOUR-REPO.git
   cd YOUR-REPO
   ```

2. **Compile**
   ```bash
   mkdir out
   javac -d out module-info.java src/scec_grp3/*.java
   ```

3. **Run**
   ```bash
   java -p out -m scec_grp3/scec_grp3.MainApp
   ```
   Run this from the project root so the relative CSV paths resolve correctly.

Alternatively, open the project in an IDE such as IntelliJ IDEA, Eclipse, or VS Code, and run `MainApp`.

## Usage

1. Choose **1. Login** from the main menu (or **0** to exit).
2. Enter your User ID and password.
3. You'll be taken to the menu for your role (student, company representative, or staff).

Login IDs come from the sample CSV files:
- **Students:** the `StudentID` (e.g. `U2310001A`)
- **Staff:** the `StaffID` (e.g. `sng001`)
- **Company representatives:** the email address

Company representatives cannot log in until a staff member approves their account.

## Business Rules

- A student can hold at most **3** active internship applications.
- Company representative accounts and internship listings must be **approved by staff** before they take effect.
- Withdrawals are **requested** by students and **reviewed** by staff.
- Once an application has been accepted, it can no longer be approved or rejected.

## Contributors

- Sujith
- Brandon
- Zi Yi
- Ahmed Ali
