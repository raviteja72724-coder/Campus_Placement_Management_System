package com.codegnan.app.cpms;

import java.sql.*;
import java.util.*;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String url = "jdbc:mysql://localhost:3306/campus_placement_db";
        String username = "User_Id";
        String password = "Your_Password";

        try (Connection con = DriverManager.getConnection(url, username, password)) {

            System.out.println("==========================================");
            System.out.println(" CAMPUS PLACEMENT MANAGEMENT SYSTEM");
            System.out.println("==========================================");
            System.out.println("Database connected successfully!");

            boolean running = true;

            // ================= MAIN MENU =================

            while (running) {

                System.out.println("\n========== MAIN MENU ==========");
                System.out.println("1. Register Student");
                System.out.println("2. Admin Menu");
                System.out.println("3. Student Menu");
                System.out.println("0. Exit");

                System.out.print("Enter your choice: ");

                int choice;

                try {
                    choice = Integer.parseInt(sc.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("Enter a valid choice.");
                    continue;
                }

                switch (choice) {

                    // =========================================
                    // 1. STUDENT REGISTRATION
                    // =========================================

                    case 1:

                        System.out.println("\n===== STUDENT REGISTRATION =====");

                        System.out.print("Enter student name: ");
                        String name = sc.nextLine().trim();

                        System.out.print("Enter department: ");
                        String department = sc.nextLine().trim();

                        if (name.isEmpty() || department.isEmpty()) {
                            System.out.println(
                                    "Name and department cannot be empty.");
                            break;
                        }

                        int[] marks = new int[6];
                        int total = 0;

                        for (int i = 0; i < 6; i++) {

                            while (true) {

                                System.out.print("Enter semester " + (i + 1)+ " percentage: ");

                                try {

                                    int mark = Integer.parseInt(sc.nextLine().trim());

                                    if (mark < 0 || mark > 100) {
                                        System.out.println("Marks must be between 0 and 100.");
                                        continue;
                                    }

                                    marks[i] = mark;
                                    total += mark;
                                    break;

                                } catch (NumberFormatException e) {
                                    System.out.println(
                                            "Enter a valid integer.");
                                }
                            }
                        }

                        double average = total / 6.0;

                        System.out.println("Average percentage: " + average);

                        System.out.print("Enter skills separated by commas: ");

                        String skillInput = sc.nextLine();

                        Set<String> skills = new HashSet<>();

                        for (String skill : skillInput.split(",")) {

                            String formattedSkill = skill.trim().toUpperCase(Locale.ROOT);

                            if (!formattedSkill.isEmpty()) {
                                skills.add(formattedSkill);
                            }
                        }

                        // Start transaction

                        try {

                            con.setAutoCommit(false);

                            int studentId;

                            // Insert student

                            String studentSql =
                                    "INSERT INTO students(student_name, department) "
                                            + "VALUES (?, ?)";

                            try (PreparedStatement ps =con.prepareStatement(studentSql,
                                            Statement.RETURN_GENERATED_KEYS)) {

                                ps.setString(1, name);
                                ps.setString(2, department);

                                ps.executeUpdate();

                                try (ResultSet rs = ps.getGeneratedKeys()) {

                                    if (!rs.next()) {
                                        throw new SQLException("Student ID was not generated.");
                                    }

                                    studentId = rs.getInt(1);
                                }
                            }

                            // Insert semester marks

                            String marksSql =
                                    "INSERT INTO student_semester_marks "
                                            + "(student_id, semester_no, percentage) "
                                            + "VALUES (?, ?, ?)";

                            try (PreparedStatement ps = con.prepareStatement(marksSql)) {

                                for (int i = 0; i < 6; i++) {

                                    ps.setInt(1, studentId);
                                    ps.setInt(2, i + 1);
                                    ps.setInt(3, marks[i]);

                                    ps.addBatch();
                                }

                                ps.executeBatch();
                            }

                            // Insert unique skills

                            String skillsSql =
                                    "INSERT INTO student_skills "
                                            + "(student_id, skill_name) "
                                            + "VALUES (?, ?)";

                            try (PreparedStatement ps = con.prepareStatement(skillsSql)) {

                                for (String skill : skills) {

                                    ps.setInt(1, studentId);
                                    ps.setString(2, skill);

                                    ps.addBatch();
                                }

                                if (!skills.isEmpty()) {
                                    ps.executeBatch();
                                }
                            }

                            // Commit transaction

                            con.commit();

                            System.out.println(
                                    "\nStudent registered successfully!");

                            System.out.println("Student ID: " + studentId);
                            System.out.println("Name: " + name);
                            System.out.println("Department: " + department);
                            System.out.println("Average: " + average);
                            System.out.println("Skills: " + skills);

                        } catch (SQLException e) {

                            try {
                                con.rollback();
                            } catch (SQLException rollbackError) {
                                System.out.println(
                                        "Rollback failed: "
                                                + rollbackError.getMessage());
                            }

                            System.out.println(
                                    "Registration failed. Transaction rolled back.");

                            System.out.println(e.getMessage());

                        } finally {

                            try {
                                con.setAutoCommit(true);
                            } catch (SQLException e) {
                                System.out.println(
                                        "Unable to restore auto-commit.");
                            }
                        }

                        break;

                    // =========================================
                    // 2. ADMIN MENU
                    // =========================================

                    case 2:

                        boolean adminRunning = true;

                        while (adminRunning) {

                            System.out.println("\n========== ADMIN MENU ==========");
                            System.out.println("1. View All Students");
                            System.out.println("2. Add a Job");
                            System.out.println("3. View All Jobs");
                            System.out.println("4. View All Applications");
                            System.out.println("5. Update Application Status");
                            System.out.println("6. Delete Student");
                            System.out.println("7. View Reports");
                            System.out.println("0. Back to Main Menu");

                            System.out.print("Enter your choice: ");

                            int adminChoice;

                            try {
                                adminChoice = Integer.parseInt(
                                        sc.nextLine().trim());
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid choice.");
                                continue;
                            }

                            switch (adminChoice) {

                                // ---------------------------------
                                // 1. VIEW ALL STUDENTS
                                // ---------------------------------

                                case 1:

                                    System.out.println(
                                            "\n===== ALL STUDENTS =====");

                                    String studentQuery =
                                            "SELECT student_id, student_name, department "
                                                    + "FROM students ORDER BY student_id";

                                    try (PreparedStatement ps = con.prepareStatement(studentQuery);
                                         ResultSet rs = ps.executeQuery()) {

                                        boolean found = false;

                                        while (rs.next()) {

                                            found = true;

                                            System.out.println(
                                                    "\nStudent ID: "
                                                            + rs.getInt("student_id"));

                                            System.out.println(
                                                    "Name: "
                                                            + rs.getString("student_name"));

                                            System.out.println(
                                                    "Department: "
                                                            + rs.getString("department"));

                                            int currentId =
                                                    rs.getInt("student_id");

                                            // Display marks

                                            String markQuery =
                                                    "SELECT semester_no, percentage "
                                                            + "FROM student_semester_marks "
                                                            + "WHERE student_id = ? "
                                                            + "ORDER BY semester_no";

                                            try (PreparedStatement mps =
                                                    con.prepareStatement(markQuery)) {

                                                mps.setInt(1, currentId);

                                                try (ResultSet mrs =
                                                        mps.executeQuery()) {

                                                    System.out.print("Marks: ");

                                                    while (mrs.next()) {
                                                        System.out.print(
                                                                "S" + mrs.getInt("semester_no")
                                                                        + "=" + mrs.getDouble("percentage")
                                                                        + "  ");
                                                    }
                                                }
                                            }

                                            // Display skills

                                            String skillQuery =
                                                    "SELECT skill_name FROM student_skills "
                                                            + "WHERE student_id = ?";

                                            try (PreparedStatement sps =
                                                    con.prepareStatement(skillQuery)) {

                                                sps.setInt(1, currentId);

                                                try (ResultSet srs =
                                                        sps.executeQuery()) {

                                                    System.out.print("\nSkills: ");

                                                    boolean skillFound = false;

                                                    while (srs.next()) {
                                                        skillFound = true;
                                                        System.out.print(
                                                                srs.getString("skill_name")
                                                                        + " ");
                                                    }

                                                    if (!skillFound) {
                                                        System.out.print("No skills");
                                                    }
                                                }
                                            }

                                            System.out.println(
                                                    "\n-----------------------------");
                                        }

                                        if (!found) {
                                            System.out.println(
                                                    "No records found.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;

                                // ---------------------------------
                                // 2. ADD A JOB
                                // ---------------------------------

                                case 2:

                                    System.out.println("\n===== ADD NEW JOB =====");

                                    System.out.print("Enter company name: ");
                                    String company = sc.nextLine().trim();

                                    System.out.print("Enter job title: ");
                                    String jobTitle = sc.nextLine().trim();

                                    if (company.isEmpty()
                                            || jobTitle.isEmpty()) {

                                        System.out.println(
                                                "Company and job title cannot be empty.");
                                        break;
                                    }

                                    double minPercentage;

                                    while (true) {

                                        System.out.print(
                                                "Enter minimum percentage: ");

                                        try {

                                            minPercentage = Double.parseDouble(
                                                    sc.nextLine().trim());

                                            if (!Double.isFinite(minPercentage)
                                                    || minPercentage < 0
                                                    || minPercentage > 100) {

                                                System.out.println(
                                                        "Enter a percentage from 0 to 100.");
                                                continue;
                                            }

                                            break;

                                        } catch (NumberFormatException e) {
                                            System.out.println(
                                                    "Enter a valid percentage.");
                                        }
                                    }

                                    String insertJob =
                                            "INSERT INTO jobs(company_name, job_title, "
                                                    + "min_percentage) VALUES (?, ?, ?)";

                                    try (PreparedStatement ps =
                                            con.prepareStatement(
                                                    insertJob,
                                                    Statement.RETURN_GENERATED_KEYS)) {

                                        ps.setString(1, company);
                                        ps.setString(2, jobTitle);
                                        ps.setDouble(3, minPercentage);

                                        int rows = ps.executeUpdate();

                                        if (rows == 1) {

                                            try (ResultSet rs =
                                                    ps.getGeneratedKeys()) {

                                                if (rs.next()) {
                                                    System.out.println(
                                                            "Job added successfully!");

                                                    System.out.println(
                                                            "Job ID: "
                                                                    + rs.getInt(1));
                                                }
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(
                                                "Unable to add job: "
                                                        + e.getMessage());
                                    }

                                    break;

                                // ---------------------------------
                                // 3. VIEW ALL JOBS
                                // ---------------------------------

                                case 3:

                                    System.out.println(
                                            "\n===== ALL AVAILABLE JOBS =====");

                                    String jobQuery =
                                            "SELECT * FROM jobs ORDER BY job_id";

                                    try (PreparedStatement ps =
                                            con.prepareStatement(jobQuery);
                                         ResultSet rs = ps.executeQuery()) {

                                        boolean found = false;

                                        while (rs.next()) {

                                            found = true;

                                            System.out.println(
                                                    "\nJob ID: "
                                                            + rs.getInt("job_id"));

                                            System.out.println(
                                                    "Company: "
                                                            + rs.getString("company_name"));

                                            System.out.println(
                                                    "Job Title: "
                                                            + rs.getString("job_title"));

                                            System.out.println(
                                                    "Minimum Percentage: "
                                                            + rs.getDouble("min_percentage"));

                                            System.out.println(
                                                    "-----------------------------");
                                        }

                                        if (!found) {
                                            System.out.println("No jobs found.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;

                                // ---------------------------------
                                // 4. VIEW ALL APPLICATIONS
                                // ---------------------------------

                                case 4:

                                    System.out.println(
                                            "\n===== ALL APPLICATIONS =====");

                                    String applicationQuery =
                                            "SELECT a.application_id, "
                                                    + "a.student_id, s.student_name, "
                                                    + "a.job_id, j.company_name, "
                                                    + "j.job_title, a.application_status "
                                                    + "FROM job_applications a "
                                                    + "JOIN students s ON a.student_id = s.student_id "
                                                    + "JOIN jobs j ON a.job_id = j.job_id "
                                                    + "ORDER BY a.application_id";

                                    try (PreparedStatement ps =
                                            con.prepareStatement(applicationQuery);
                                         ResultSet rs = ps.executeQuery()) {

                                        boolean found = false;

                                        while (rs.next()) {

                                            found = true;

                                            System.out.println(
                                                    "\nApplication ID: "
                                                            + rs.getInt("application_id"));

                                            System.out.println(
                                                    "Student ID: "
                                                            + rs.getInt("student_id"));

                                            System.out.println(
                                                    "Student Name: "
                                                            + rs.getString("student_name"));

                                            System.out.println(
                                                    "Job ID: "
                                                            + rs.getInt("job_id"));

                                            System.out.println(
                                                    "Company: "
                                                            + rs.getString("company_name"));

                                            System.out.println(
                                                    "Job Title: "
                                                            + rs.getString("job_title"));

                                            System.out.println(
                                                    "Status: "
                                                            + rs.getString("application_status"));

                                            System.out.println(
                                                    "-----------------------------");
                                        }

                                        if (!found) {
                                            System.out.println(
                                                    "No applications found.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;

                                // ---------------------------------
                                // 5. UPDATE APPLICATION STATUS
                                // ---------------------------------

                                case 5:

                                    System.out.println(
                                            "\n===== UPDATE APPLICATION STATUS =====");

                                    int applicationId;

                                    while (true) {

                                        System.out.print(
                                                "Enter application ID: ");

                                        try {
                                            applicationId = Integer.parseInt(
                                                    sc.nextLine().trim());

                                            if (applicationId <= 0) {
                                                System.out.println(
                                                        "Enter a valid positive ID.");
                                                continue;
                                            }

                                            break;

                                        } catch (NumberFormatException e) {
                                            System.out.println(
                                                    "Enter a valid application ID.");
                                        }
                                    }

                                    System.out.println("1. SELECTED");
                                    System.out.println("2. REJECTED");

                                    System.out.print(
                                            "Choose new status: ");

                                    int statusChoice;

                                    try {
                                        statusChoice = Integer.parseInt(
                                                sc.nextLine().trim());
                                    } catch (NumberFormatException e) {
                                        System.out.println(
                                                "Invalid status choice.");
                                        break;
                                    }

                                    String newStatus;

                                    if (statusChoice == 1) {
                                        newStatus = "SELECTED";
                                    } else if (statusChoice == 2) {
                                        newStatus = "REJECTED";
                                    } else {
                                        System.out.println(
                                                "Invalid status choice.");
                                        break;
                                    }

                                    String updateSql =
                                            "UPDATE job_applications "
                                                    + "SET application_status = ? "
                                                    + "WHERE application_id = ? "
                                                    + "AND application_status = 'PENDING'";

                                    try (PreparedStatement ps =
                                            con.prepareStatement(updateSql)) {

                                        ps.setString(1, newStatus);
                                        ps.setInt(2, applicationId);

                                        int rows = ps.executeUpdate();

                                        if (rows == 1) {
                                            System.out.println(
                                                    "Application status updated successfully!");
                                        } else {
                                            System.out.println(
                                                    "Application not found or already decided.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;

                                // ---------------------------------
                                // 6. DELETE STUDENT
                                // ---------------------------------

                                case 6:

                                    System.out.println("\n===== DELETE STUDENT =====");

                                    int deleteStudentId;

                                    while (true) {

                                        System.out.print("Enter Student ID to delete: ");

                                        try {
                                            deleteStudentId = Integer.parseInt(
                                                    sc.nextLine().trim());

                                            if (deleteStudentId <= 0) {
                                                System.out.println(
                                                        "Enter a valid positive Student ID.");
                                                continue;
                                            }

                                            break;

                                        } catch (NumberFormatException e) {
                                            System.out.println(
                                                    "Enter a valid Student ID.");
                                        }
                                    }

                                    // Verify that the student exists
                                    boolean studentFound = false;

                                    String checkStudentSql =
                                            "SELECT student_name, department FROM students "
                                                    + "WHERE student_id = ?";

                                    try (PreparedStatement ps =
                                            con.prepareStatement(checkStudentSql)) {

                                        ps.setInt(1, deleteStudentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            if (rs.next()) {
                                                studentFound = true;

                                                System.out.println("Student Name: "
                                                        + rs.getString("student_name"));
                                                System.out.println("Department: "
                                                        + rs.getString("department"));
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(
                                                "Unable to verify student: " + e.getMessage());
                                        break;
                                    }

                                    if (!studentFound) {
                                        System.out.println("Student ID not found.");
                                        break;
                                    }

                                    System.out.print(
                                            "Delete this student and all related records? (Y/N): ");
                                    String confirmation = sc.nextLine().trim();

                                    if (!confirmation.equalsIgnoreCase("Y")) {
                                        System.out.println("Student deletion cancelled.");
                                        break;
                                    }

                                    boolean previousAutoCommit = true;

                                    try {

                                        previousAutoCommit = con.getAutoCommit();
                                        con.setAutoCommit(false);

                                        // Delete applications first because they reference the student
                                        String deleteApplicationsSql =
                                                "DELETE FROM job_applications WHERE student_id = ?";

                                        try (PreparedStatement ps =
                                                con.prepareStatement(deleteApplicationsSql)) {
                                            ps.setInt(1, deleteStudentId);
                                            ps.executeUpdate();
                                        }

                                        // Delete semester marks
                                        String deleteMarksSql =
                                                "DELETE FROM student_semester_marks WHERE student_id = ?";

                                        try (PreparedStatement ps =
                                                con.prepareStatement(deleteMarksSql)) {
                                            ps.setInt(1, deleteStudentId);
                                            ps.executeUpdate();
                                        }

                                        // Delete skills
                                        String deleteSkillsSql =
                                                "DELETE FROM student_skills WHERE student_id = ?";

                                        try (PreparedStatement ps =
                                                con.prepareStatement(deleteSkillsSql)) {
                                            ps.setInt(1, deleteStudentId);
                                            ps.executeUpdate();
                                        }

                                        // Delete the student record
                                        String deleteStudentSql =
                                                "DELETE FROM students WHERE student_id = ?";

                                        try (PreparedStatement ps =
                                                con.prepareStatement(deleteStudentSql)) {

                                            ps.setInt(1, deleteStudentId);

                                            int deletedRows = ps.executeUpdate();

                                            if (deletedRows == 1) {
                                                con.commit();
                                                System.out.println(
                                                        "Student and all related records deleted successfully.");
                                            } else {
                                                con.rollback();
                                                System.out.println(
                                                        "Student was not deleted. Transaction rolled back.");
                                            }
                                        }

                                    } catch (SQLException e) {

                                        try {
                                            con.rollback();
                                        } catch (SQLException rollbackError) {
                                            System.out.println(
                                                    "Rollback failed: " + rollbackError.getMessage());
                                        }

                                        System.out.println(
                                                "Student deletion failed: " + e.getMessage());

                                    } finally {

                                        try {
                                            con.setAutoCommit(previousAutoCommit);
                                        } catch (SQLException e) {
                                            System.out.println(
                                                    "Unable to restore auto-commit: " + e.getMessage());
                                        }
                                    }

                                    break;

                                // ---------------------------------
                                // 7. VIEW REPORTS
                                // ---------------------------------

                                case 7:

                                    System.out.println(
                                            "\n===== PLACEMENT REPORTS =====");

                                    String countSql =
                                            "SELECT "
                                                    + "(SELECT COUNT(*) FROM students) AS total_students, "
                                                    + "(SELECT COUNT(*) FROM jobs) AS total_jobs, "
                                                    + "(SELECT COUNT(*) FROM job_applications) AS total_applications";

                                    try (PreparedStatement ps =
                                            con.prepareStatement(countSql);
                                         ResultSet rs = ps.executeQuery()) {

                                        if (rs.next()) {

                                            System.out.println(
                                                    "Total Students: "
                                                            + rs.getInt("total_students"));

                                            System.out.println(
                                                    "Total Jobs: "
                                                            + rs.getInt("total_jobs"));

                                            System.out.println(
                                                    "Total Applications: "
                                                            + rs.getInt("total_applications"));
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    int pending = 0;
                                    int selected = 0;
                                    int rejected = 0;

                                    String reportSql =
                                            "SELECT application_status, COUNT(*) AS total "
                                                    + "FROM job_applications "
                                                    + "GROUP BY application_status";

                                    try (PreparedStatement ps =
                                            con.prepareStatement(reportSql);
                                         ResultSet rs = ps.executeQuery()) {

                                        while (rs.next()) {

                                            String status =
                                                    rs.getString("application_status");

                                            int count = rs.getInt("total");

                                            if ("PENDING".equals(status)) {
                                                pending = count;
                                            } else if ("SELECTED".equals(status)) {
                                                selected = count;
                                            } else if ("REJECTED".equals(status)) {
                                                rejected = count;
                                            }
                                        }

                                        System.out.println(
                                                "\nApplication Status Report");

                                        System.out.println(
                                                "Pending: " + pending);

                                        System.out.println(
                                                "Selected: " + selected);

                                        System.out.println(
                                                "Rejected: " + rejected);

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;

                                case 0:

                                    adminRunning = false;
                                    break;

                                default:

                                    System.out.println(
                                            "Invalid admin choice.");
                            }
                        }

                        break;

                    // =========================================
                    // 3. STUDENT MENU
                    // =========================================

                    case 3:

                        System.out.println("\n===== STUDENT LOGIN =====");

                        int loggedStudentId;

                        while (true) {

                            System.out.print("Enter your student ID: ");

                            try {

                                loggedStudentId = Integer.parseInt(
                                        sc.nextLine().trim());

                                if (loggedStudentId <= 0) {
                                    System.out.println(
                                            "Enter a valid student ID.");
                                    continue;
                                }

                                break;

                            } catch (NumberFormatException e) {
                                System.out.println(
                                        "Enter a valid student ID.");
                            }
                        }

                        // Verify student exists

                        boolean studentExists = false;

                        String verifySql =
                                "SELECT student_id FROM students "
                                        + "WHERE student_id = ?";

                        try (PreparedStatement ps =
                                con.prepareStatement(verifySql)) {

                            ps.setInt(1, loggedStudentId);

                            try (ResultSet rs = ps.executeQuery()) {
                                studentExists = rs.next();
                            }

                        } catch (SQLException e) {
                            System.out.println(e.getMessage());
                            break;
                        }

                        if (!studentExists) {
                            System.out.println("Student not found.");
                            break;
                        }

                        boolean studentRunning = true;

                        while (studentRunning) {

                            System.out.println("\n========== STUDENT MENU ==========");
                            System.out.println("1. View My Profile");
                            System.out.println("2. View Available Jobs");
                            System.out.println("3. Apply for a Job");
                            System.out.println("4. View My Applications");
                            System.out.println("0. Back to Main Menu");

                            System.out.print("Enter your choice: ");

                            int studentChoice;

                            try {
                                studentChoice = Integer.parseInt(
                                        sc.nextLine().trim());
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid choice.");
                                continue;
                            }

                            switch (studentChoice) {

                                // ---------------------------------
                                // 1. VIEW MY PROFILE
                                // ---------------------------------

                                case 1:

                                    System.out.println(
                                            "\n===== MY PROFILE =====");

                                    String profileSql =
                                            "SELECT student_name, department "
                                                    + "FROM students WHERE student_id = ?";

                                    try (PreparedStatement ps =
                                            con.prepareStatement(profileSql)) {

                                        ps.setInt(1, loggedStudentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            if (rs.next()) {

                                                System.out.println(
                                                        "Student ID: "
                                                                + loggedStudentId);

                                                System.out.println(
                                                        "Name: "
                                                                + rs.getString("student_name"));

                                                System.out.println(
                                                        "Department: "
                                                                + rs.getString("department"));
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    // Display semester marks

                                    String profileMarksSql =
                                            "SELECT semester_no, percentage "
                                                    + "FROM student_semester_marks "
                                                    + "WHERE student_id = ? "
                                                    + "ORDER BY semester_no";

                                    int profileTotal = 0;
                                    int profileCount = 0;

                                    try (PreparedStatement ps =
                                            con.prepareStatement(profileMarksSql)) {

                                        ps.setInt(1, loggedStudentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            System.out.println("\nSemester Marks:");

                                            while (rs.next()) {

                                                System.out.println(
                                                        "Semester "
                                                                + rs.getInt("semester_no")
                                                                + ": "
                                                                + rs.getDouble("percentage"));

                                                profileTotal += rs.getDouble("percentage");
                                                profileCount++;
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    if (profileCount > 0) {
                                        System.out.printf(
                                                "Average Percentage: %.2f%n",
                                                (double) profileTotal / profileCount);
                                    }

                                    // Display skills

                                    String profileSkillsSql =
                                            "SELECT skill_name FROM student_skills "
                                                    + "WHERE student_id = ?";

                                    try (PreparedStatement ps =
                                            con.prepareStatement(profileSkillsSql)) {

                                        ps.setInt(1, loggedStudentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            System.out.print("Skills: ");

                                            boolean hasSkills = false;

                                            while (rs.next()) {
                                                hasSkills = true;
                                                System.out.print(
                                                        rs.getString("skill_name") + " ");
                                            }

                                            if (!hasSkills) {
                                                System.out.print("No skills added");
                                            }

                                            System.out.println();
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;

                                // ---------------------------------
                                // 2. VIEW AVAILABLE JOBS
                                // ---------------------------------

                                case 2:

                                    System.out.println(
                                            "\n===== AVAILABLE JOBS =====");

                                    String availableJobsSql =
                                            "SELECT job_id, company_name, job_title, "
                                                    + "min_percentage FROM jobs "
                                                    + "ORDER BY job_id";

                                    try (PreparedStatement ps =
                                            con.prepareStatement(availableJobsSql);
                                         ResultSet rs = ps.executeQuery()) {

                                        boolean found = false;

                                        while (rs.next()) {

                                            found = true;

                                            System.out.println(
                                                    "\nJob ID: "
                                                            + rs.getInt("job_id"));

                                            System.out.println(
                                                    "Company: "
                                                            + rs.getString("company_name"));

                                            System.out.println(
                                                    "Job Title: "
                                                            + rs.getString("job_title"));

                                            System.out.println(
                                                    "Minimum Percentage: "
                                                            + rs.getDouble("min_percentage"));

                                            System.out.println(
                                                    "-----------------------------");
                                        }

                                        if (!found) {
                                            System.out.println(
                                                    "No jobs available.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;

                                // ---------------------------------
                                // 3. APPLY FOR A JOB
                                // ---------------------------------

                                case 3:

                                    System.out.println(
                                            "\n===== APPLY FOR A JOB =====");

                                    int selectedJobId;

                                    while (true) {

                                        System.out.print("Enter Job ID: ");

                                        try {

                                            selectedJobId = Integer.parseInt(
                                                    sc.nextLine().trim());

                                            if (selectedJobId <= 0) {
                                                System.out.println(
                                                        "Enter a valid job ID.");
                                                continue;
                                            }

                                            break;

                                        } catch (NumberFormatException e) {
                                            System.out.println(
                                                    "Enter a valid job ID.");
                                        }
                                    }

                                    // Calculate student average

                                    double studentAverage = -1;

                                    String averageSql =
                                            "SELECT AVG(percentage) AS average "
                                                    + "FROM student_semester_marks "
                                                    + "WHERE student_id = ?";

                                    try (PreparedStatement ps =
                                            con.prepareStatement(averageSql)) {

                                        ps.setInt(1, loggedStudentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            if (rs.next()) {
                                                studentAverage =
                                                        rs.getDouble("average");

                                                if (rs.wasNull()) {
                                                    studentAverage = -1;
                                                }
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                        break;
                                    }

                                    if (studentAverage < 0) {
                                        System.out.println(
                                                "Student marks are unavailable.");
                                        break;
                                    }

                                    // Check job exists and read minimum

                                    double requiredPercentage = -1;
                                    boolean jobExists = false;

                                    String jobCheckSql =
                                            "SELECT min_percentage FROM jobs "
                                                    + "WHERE job_id = ?";

                                    try (PreparedStatement ps =
                                            con.prepareStatement(jobCheckSql)) {

                                        ps.setInt(1, selectedJobId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            if (rs.next()) {
                                                jobExists = true;
                                                requiredPercentage =
                                                        rs.getDouble("min_percentage");
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                        break;
                                    }

                                    if (!jobExists) {
                                        System.out.println("Job not found.");
                                        break;
                                    }

                                    System.out.printf(
                                            "Your average: %.2f%%%n",
                                            studentAverage);

                                    System.out.printf(
                                            "Required average: %.2f%%%n",
                                            requiredPercentage);

                                    // Check eligibility

                                    if (studentAverage < requiredPercentage) {

                                        System.out.println(
                                                "Sorry! You are not eligible for this job.");

                                        break;
                                    }

                                    // Check duplicate application

                                    boolean alreadyApplied = false;

                                    String duplicateSql =
                                            "SELECT application_id FROM job_applications "
                                                    + "WHERE student_id = ? AND job_id = ?";

                                    try (PreparedStatement ps =
                                            con.prepareStatement(duplicateSql)) {

                                        ps.setInt(1, loggedStudentId);
                                        ps.setInt(2, selectedJobId);

                                        try (ResultSet rs = ps.executeQuery()) {
                                            alreadyApplied = rs.next();
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                        break;
                                    }

                                    if (alreadyApplied) {
                                        System.out.println(
                                                "You have already applied for this job.");
                                        break;
                                    }

                                    // Insert application

                                    String applySql =
                                            "INSERT INTO job_applications "
                                                    + "(student_id, job_id, application_status) "
                                                    + "VALUES (?, ?, 'PENDING')";

                                    try (PreparedStatement ps =
                                            con.prepareStatement(
                                                    applySql,
                                                    Statement.RETURN_GENERATED_KEYS)) {

                                        ps.setInt(1, loggedStudentId);
                                        ps.setInt(2, selectedJobId);

                                        int rows = ps.executeUpdate();

                                        if (rows == 1) {

                                            try (ResultSet rs =
                                                    ps.getGeneratedKeys()) {

                                                if (rs.next()) {
                                                    System.out.println(
                                                            "Application submitted successfully!");

                                                    System.out.println(
                                                            "Application ID: "
                                                                    + rs.getInt(1));
                                                }
                                            }

                                            System.out.println(
                                                    "Application Status: PENDING");
                                        }

                                    } catch (SQLIntegrityConstraintViolationException e) {

                                        System.out.println(
                                                "Duplicate application is not allowed.");

                                    } catch (SQLException e) {

                                        System.out.println(
                                                "Unable to submit application: "
                                                        + e.getMessage());
                                    }

                                    break;

                                // ---------------------------------
                                // 4. VIEW MY APPLICATIONS
                                // ---------------------------------

                                case 4:

                                    System.out.println(
                                            "\n===== MY APPLICATIONS =====");

                                    String myApplicationsSql =
                                            "SELECT a.application_id, j.company_name, "
                                                    + "j.job_title, a.application_status "
                                                    + "FROM job_applications a "
                                                    + "JOIN jobs j ON a.job_id = j.job_id "
                                                    + "WHERE a.student_id = ? "
                                                    + "ORDER BY a.application_id";

                                    try (PreparedStatement ps =
                                            con.prepareStatement(myApplicationsSql)) {

                                        ps.setInt(1, loggedStudentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            boolean found = false;

                                            while (rs.next()) {

                                                found = true;

                                                System.out.println(
                                                        "\nApplication ID: "
                                                                + rs.getInt("application_id"));

                                                System.out.println(
                                                        "Company: "
                                                                + rs.getString("company_name"));

                                                System.out.println(
                                                        "Job Title: "
                                                                + rs.getString("job_title"));

                                                System.out.println(
                                                        "Status: "
                                                                + rs.getString("application_status"));

                                                System.out.println(
                                                        "-----------------------------");
                                            }

                                            if (!found) {
                                                System.out.println(
                                                        "No applications found.");
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;

                                case 0:

                                    studentRunning = false;
                                    break;

                                default:

                                    System.out.println(
                                            "Invalid student choice.");
                            }
                        }

                        break;

                    // =========================================
                    // 0. EXIT APPLICATION
                    // =========================================

                    case 0:

                        running = false;

                        System.out.println(
                                "\nThank you for using Campus Placement Management System!");

                        break;

                    default:

                        System.out.println("Invalid menu choice.");
                }
            }

        } catch (SQLException e) {

            System.out.println("Database connection failed!");
            e.printStackTrace();

        } finally {

            sc.close();
        }
    }
}