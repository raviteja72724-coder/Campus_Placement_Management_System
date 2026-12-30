# Campus Placement Management System

A menu-driven Java console application that manages student profiles, job listings, placement applications, and placement reports using JDBC and MySQL.

## Features

### Student
- Register with name, department, six semester percentages, and skills.
- View personal profile, semester marks, average percentage, and skills.
- View available jobs.
- Apply for jobs when the academic eligibility requirement is met.
- View personal application status.

### Admin
- View all registered students and their marks and skills.
- Add and view job listings.
- View all student applications.
- Change pending applications to SELECTED or REJECTED.
- Delete a student and related records.
- View placement totals and application-status reports.

## Technology
- Java
- JDBC
- MySQL
- MySQL Connector/J
- Scanner, PreparedStatement, ResultSet, batch updates, and JDBC transactions

## Database tables
- `students`
- `student_semester_marks`
- `student_skills`
- `jobs`
- `job_applications`

The schema uses primary keys, foreign keys, unique constraints, and check constraints. Student registration inserts the student, six semester marks, and skills in one transaction.

## Setup

1. Install a JDK and MySQL Server.
2. Create a MySQL database named `campus_placement_db`.
3. Create the five tables listed above with the required keys and constraints.
4. Add MySQL Connector/J to the project's classpath.
5. Configure the JDBC URL, username, and password using environment variables. Do not commit database credentials.
6. Run `com.codegnan.app.cpms.Main`.

Example JDBC URL:

```text
jdbc:mysql://localhost:3306/campus_placement_db
```

## Business rules
- Registration requires exactly six semester marks, each from 0 to 100.
- The average is the arithmetic average of the six percentages.
- Skills are trimmed, converted to uppercase, and de-duplicated.
- A student is eligible when their average is greater than or equal to the job's minimum percentage.
- A student can apply only once to a particular job.
- New applications start with PENDING status.
- Only PENDING applications can be changed to SELECTED or REJECTED.

## Security note
Keep database credentials outside source control. If a real password has ever been committed or shared, change it and use a new credential.

## Project structure

```text
src/
  com/
    codegnan/
      app/
        cpms/
          Main.java
```

