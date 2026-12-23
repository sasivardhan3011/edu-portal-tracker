# EduTrack

A dark-themed desktop **Student & Academic Portal Management System** built with **Java Swing** and **MySQL (JDBC)**. EduTrack streamlines managing departments, courses, students, attendance, internal assessment marks, and academic reports from a single dashboard.

## Features

- **Admin Authentication (`Login`)**
  - Sign in using username or email with SHA-256 password hashing.
  - Admin account registration and password recovery via time-limited email reset codes (10-minute expiry) using Gmail SMTP (`javax.mail`).
- **Dashboard (`Dashboard`)**
  - Live summary counts for students, courses, departments, and attendance records.
  - Recent students overview and attendance breakdown bar chart.
  - Quick navigation across all modules.
- **Department Management (`DepartmentManagement`)**
  - Add, update, delete, and search academic departments (`department_name`, `department_code`).
- **Course Management (`CoursesManagement`)**
  - Add, update, delete, and search courses linked to departments, including course code and duration in years.
- **Student Management (`StudentManagement`)**
  - Full CRUD and search for student profiles (registration number, full name, email, phone, gender, date of birth, department, course, admission date, academic year, and status).
  - Cascading department → course dropdown selection.
- **Attendance Management (`AttendanceManagement`)**
  - Mark, update, delete, and search daily student attendance records with live attendance summaries (`ON DUPLICATE KEY UPDATE`).
- **Marks Management (`MarksManagement`)**
  - Track subject-wise internal assessment marks converted to a **50-mark total** with real-time calculation:
    | Assessment | Conducted Max | Converted Max |
    | --- | :---: | :---: |
    | Mid Semester Exam I | 25 | 20 |
    | Lab Performance | 50 | 15 |
    | CLA 1 | 10 | 5 |
    | CLA 2 | 10 | 5 |
    | CLA 3 | 10 | 5 |
    | **Total** | — | **50** |
  - Displays subjects with marks, average percentage, and highest percentage per student.
- **Reports (`ReportsManagement` & `StudentIndividualReport`)**
  - Aggregated student report combining department, course, attendance, and marks.
  - Search/filter records, **export to CSV**, and **print** full or individual student reports (including Print / Save as PDF).
- **Consistent Dark UI (`EduTrackTheme`)**
  - Shared dark color palette and component styling across Swing frames.

## Tech Stack

- **Language & UI:** Java (Swing / AWT) — tested with Java 26
- **Database:** MySQL (via JDBC)
- **Libraries** (included in `lib/`):
  - `mysql-connector-j-26.10.0.jar` — MySQL JDBC driver
  - `javax.mail-1.6.2.jar` — Gmail SMTP support for password reset emails
  - `javax.activation-1.2.0.jar` — JavaBeans Activation Framework (required by `javax.mail`)

## Project Structure

```text
EduTrack/
├── src/
│   ├── Login.java                   # Application entry point, login, registration & password reset
│   ├── Dashboard.java               # Main dashboard with stats, recent students & bar chart
│   ├── DepartmentManagement.java    # Department CRUD & search
│   ├── CoursesManagement.java       # Course CRUD & search
│   ├── StudentManagement.java       # Student CRUD & search
│   ├── AttendanceManagement.java    # Daily attendance tracking
│   ├── MarksManagement.java         # Internal assessment marks & conversion
│   ├── ReportsManagement.java       # Aggregate reports, CSV export & printing
│   ├── StudentIndividualReport.java # Individual student report & Print/Save as PDF
│   ├── EduTrackTheme.java           # Shared dark theme styling
│   ├── DBConnection.java            # MySQL JDBC connection helper
│   └── TestConnection.java          # Standalone database connectivity check
├── lib/
│   ├── mysql-connector-j-26.10.0.jar
│   ├── javax.mail-1.6.2.jar
│   └── javax.activation-1.2.0.jar
└── Backup/                          # Archived backup copies of earlier source files
```

## Database Setup

Create a MySQL database named `edutrack` and update the connection details (`URL`, `USER`, `PASSWORD`) in `src/DBConnection.java` to match your local MySQL server.

The application queries the following tables:

- `admins` (`admin_id`, `full_name`, `username`, `email`, `password_hash`)
- `password_reset_codes` (`reset_id`, `admin_id`, `reset_code`, `expires_at`, `used`)
- `departments` (`department_id`, `department_name`, `department_code`)
- `courses` (`course_id`, `course_name`, `course_code`, `department_id`, `duration_years`)
- `students` (`student_id`, `registration_number`, `full_name`, `email`, `phone`, `gender`, `date_of_birth`, `department_id`, `course_id`, `admission_date`, `academic_year`, `status`)
- `attendance` (`attendance_id`, `student_id`, `attendance_date`, `attendance_status`)
- `marks` (`mark_id`, `student_id`, `subject_name`, `total_marks`, `obtained_marks`, `mid_conducted`, `lab_conducted`, `cla1_conducted`, `cla2_conducted`, `cla3_conducted`, `exam_date`)

## Email Configuration (Password Reset)

Password reset emails use Gmail SMTP over TLS (`smtp.gmail.com:587`). Set these environment variables before launching the app if you want to enable password reset emails:

- `EDUTRACK_MAIL_USERNAME` — Sender Gmail address
- `EDUTRACK_MAIL_APP_PASSWORD` — Gmail App Password (not your regular account password)

## Getting Started

### Windows (PowerShell)

1. **Compile all sources:**
   ```powershell
   javac -cp "lib/*" -d . src/*.java
   ```

2. **Test the database connection (optional):**
   ```powershell
   java -cp ".;lib/*" TestConnection
   ```

3. **Run EduTrack:**
   ```powershell
   java -cp ".;lib/*" Login
   ```

### Linux / macOS

1. **Compile all sources:**
   ```bash
   javac -cp "lib/*" -d . src/*.java
   ```

2. **Test the database connection (optional):**
   ```bash
   java -cp ".:lib/*" TestConnection
   ```

3. **Run EduTrack:**
   ```bash
   java -cp ".:lib/*" Login
   ```
