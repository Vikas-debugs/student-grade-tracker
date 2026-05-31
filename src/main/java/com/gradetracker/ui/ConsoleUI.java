package com.gradetracker.ui;

import com.gradetracker.model.Student;
import com.gradetracker.service.GradeService;
import com.gradetracker.service.ReportGenerator;

import java.util.Optional;
import java.util.Scanner;

/**
 * Menu-driven console interface for the Student Grade Tracker.
 */
public class ConsoleUI {

    private final GradeService service     = new GradeService();
    private final ReportGenerator reporter = new ReportGenerator();
    private final Scanner scanner          = new Scanner(System.in);

    // ── Entry point ───────────────────────────────────────────────────────────

    public void start() {
        printBanner();
        loadSampleData();   // pre-populate so demo works immediately

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Enter choice: ", 0, 7);
            switch (choice) {
                case 1 -> addStudent();
                case 2 -> addGradeToStudent();
                case 3 -> viewStudent();
                case 4 -> removeStudent();
                case 5 -> removeGradeFromStudent();
                case 6 -> reporter.printSummaryReport(service);
                case 7 -> searchStudent();
                case 0 -> running = false;
            }
        }
        System.out.println("\n  Thank you for using Student Grade Tracker. Goodbye!\n");
    }

    // ── Menus ─────────────────────────────────────────────────────────────────

    private void printBanner() {
        System.out.println("""
                
                ╔══════════════════════════════════════════╗
                ║       STUDENT GRADE TRACKER v1.0         ║
                ║      Manage • Analyse • Report            ║
                ╚══════════════════════════════════════════╝
                """);
    }

    private void printMainMenu() {
        System.out.println("""
                ─────────────────── MAIN MENU ───────────────────
                  1. Add New Student
                  2. Add Grade to Student
                  3. View Student Report
                  4. Remove Student
                  5. Remove Grade from Student
                  6. View Full Class Summary Report
                  7. Search Student
                  0. Exit
                ─────────────────────────────────────────────────""");
    }

    // ── Action handlers ───────────────────────────────────────────────────────

    private void addStudent() {
        System.out.println("\n─── Add New Student ───────────────────");
        String name = readNonEmpty("Enter student name: ");
        Student s = service.addStudent(name);
        System.out.printf("  ✔  Student '%s' added with ID: %s%n%n", s.getName(), s.getId());

        // Optionally add grades right away
        System.out.print("  Add grades now? (y/n): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            addGradesFor(s);
        }
    }

    private void addGradeToStudent() {
        System.out.println("\n─── Add Grade ─────────────────────────");
        Optional<Student> opt = lookupStudent();
        if (opt.isEmpty()) return;
        addGradesFor(opt.get());
    }

    private void addGradesFor(Student s) {
        System.out.printf("  Adding grades for: %s%n", s.getName());
        System.out.println("  (Enter -1 to stop)");
        while (true) {
            System.out.print("  Grade: ");
            String input = scanner.nextLine().trim();
            try {
                double g = Double.parseDouble(input);
                if (g == -1) break;
                s.addGrade(g);
                System.out.printf("    ✔  Grade %.1f added. (Total grades: %d)%n",
                        g, s.getGradeCount());
            } catch (IllegalArgumentException e) {
                System.out.println("    ✘  " + e.getMessage() + " Try again.");
            }
        }
        System.out.println();
    }

    private void viewStudent() {
        System.out.println("\n─── View Student Report ───────────────");
        Optional<Student> opt = lookupStudent();
        opt.ifPresent(reporter::printStudentReport);
        if (opt.isEmpty()) System.out.println();
    }

    private void removeStudent() {
        System.out.println("\n─── Remove Student ────────────────────");
        String id = readNonEmpty("Enter Student ID to remove: ").toUpperCase();
        if (service.removeStudent(id)) {
            System.out.printf("  ✔  Student %s removed.%n%n", id);
        } else {
            System.out.printf("  ✘  No student found with ID: %s%n%n", id);
        }
    }

    private void removeGradeFromStudent() {
        System.out.println("\n─── Remove Grade ──────────────────────");
        Optional<Student> opt = lookupStudent();
        if (opt.isEmpty()) return;

        Student s = opt.get();
        reporter.printStudentReport(s);

        if (s.getGradeCount() == 0) {
            System.out.println("  No grades to remove.\n");
            return;
        }

        int idx = readInt("Enter grade index to remove (1-" + s.getGradeCount() + "): ",
                1, s.getGradeCount()) - 1;

        double removed = s.getGrades().get(idx);
        if (s.removeGrade(idx)) {
            System.out.printf("  ✔  Grade %.1f removed.%n%n", removed);
        } else {
            System.out.println("  ✘  Could not remove grade.\n");
        }
    }

    private void searchStudent() {
        System.out.println("\n─── Search Student ────────────────────");
        System.out.println("  1. Search by ID");
        System.out.println("  2. Search by Name");
        int choice = readInt("  Choice: ", 1, 2);

        if (choice == 1) {
            String id = readNonEmpty("  Enter Student ID: ").toUpperCase();
            service.findById(id).ifPresentOrElse(
                    reporter::printStudentReport,
                    () -> System.out.println("  ✘  No student with ID: " + id + "\n"));
        } else {
            String name = readNonEmpty("  Enter Student Name: ");
            service.findByName(name).ifPresentOrElse(
                    reporter::printStudentReport,
                    () -> System.out.println("  ✘  No student named: " + name + "\n"));
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Ask user to identify a student by ID or name. */
    private Optional<Student> lookupStudent() {
        if (!service.hasStudents()) {
            System.out.println("  No students in the system yet.\n");
            return Optional.empty();
        }
        System.out.println("  1. Find by ID   2. Find by Name");
        int choice = readInt("  Choice: ", 1, 2);

        if (choice == 1) {
            String id = readNonEmpty("  Student ID: ").toUpperCase();
            Optional<Student> opt = service.findById(id);
            if (opt.isEmpty()) System.out.println("  ✘  Not found.\n");
            return opt;
        } else {
            String name = readNonEmpty("  Student Name: ");
            Optional<Student> opt = service.findByName(name);
            if (opt.isEmpty()) System.out.println("  ✘  Not found.\n");
            return opt;
        }
    }

    private String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String val = scanner.nextLine().trim();
            if (!val.isEmpty()) return val;
            System.out.println("  Input cannot be empty.");
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                if (val >= min && val <= max) return val;
                System.out.printf("  Please enter a number between %d and %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("  Invalid input. Enter a number.");
            }
        }
    }

    // ── Sample data ───────────────────────────────────────────────────────────

    private void loadSampleData() {
        String[][] data = {
            {"Alice Johnson",  "92", "88", "95", "90", "87"},
            {"Bob Smith",      "75", "82", "78", "80", "72"},
            {"Carol Williams", "60", "55", "65", "58", "62"},
            {"David Lee",      "95", "98", "92", "97", "99"},
            {"Eva Brown",      "45", "50", "55", "48", "52"},
        };

        System.out.println("  ▶  Loading sample data...");
        for (String[] row : data) {
            Student s = service.addStudent(row[0]);
            for (int i = 1; i < row.length; i++) {
                s.addGrade(Double.parseDouble(row[i]));
            }
        }
        System.out.println("  ✔  5 sample students loaded.\n");
    }
}
