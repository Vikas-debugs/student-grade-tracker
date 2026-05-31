# 📚 Student Grade Tracker

A console-based Java application to **input, manage, and report** student grades
with per-student and class-wide statistics.

---

## Project Structure

```
StudentGradeTracker/
└── src/main/java/com/gradetracker/
    ├── Main.java                    ← Entry point
    ├── GradeTrackerTest.java        ← Self-contained test suite
    ├── model/
    │   └── Student.java             ← Student entity + per-student stats
    ├── service/
    │   ├── GradeService.java        ← CRUD + class-wide statistics
    │   └── ReportGenerator.java     ← All formatted console output
    └── ui/
        └── ConsoleUI.java           ← Interactive menu-driven interface
```

---

## Features

| Feature | Detail |
|---|---|
| Add / remove students | Auto-assigned ID (S1001, S1002, …) |
| Add / remove grades | Validates 0–100 range |
| Per-student stats | Average · Highest · Lowest · Letter grade · Pass/Fail |
| Class-wide stats | Class average · Top/lowest performer · Pass-fail count |
| Full summary report | Tabular view + ranking + grade distribution |
| Search | By student ID or name |
| Sample data | 5 pre-loaded students for immediate demo |

---

## Build & Run

### Requirements
- Java 17 or later (`java --version`)

### Compile
```bash
cd StudentGradeTracker
mkdir -p out
find src -name "*.java" | xargs javac -d out
```

### Run the application
```bash
java -cp out com.gradetracker.Main
```

### Run the test suite
```bash
java -cp out com.gradetracker.GradeTrackerTest
```

---

## Menu Options

```
1. Add New Student
2. Add Grade to Student
3. View Student Report
4. Remove Student
5. Remove Grade from Student
6. View Full Class Summary Report
7. Search Student
0. Exit
```

---

## Sample Output

```
  Student : David Lee             ID : S1004
  Grades  : 95.0  98.0  92.0  97.0  99.0
  Average : 96.20  |  Highest : 99.0  |  Lowest : 92.0
  Grade   : A       |  Status  : PASS
```

---

## Grade Scale

| Range | Letter | Status |
|---|---|---|
| 90 – 100 | A | PASS |
| 80 – 89  | B | PASS |
| 70 – 79  | C | PASS |
| 60 – 69  | D | PASS |
| 0  – 59  | F | FAIL |
