package com.gradetracker.service;

import com.gradetracker.model.Student;

import java.util.List;
import java.util.Map;

/**
 * Responsible for all formatted console output / reports.
 */
public class ReportGenerator {

    private static final String DIVIDER  = "=".repeat(70);
    private static final String THIN     = "-".repeat(70);

    // ── Individual student card ───────────────────────────────────────────────

    public void printStudentReport(Student s) {
        System.out.println(THIN);
        System.out.printf("  Student : %-20s  ID : %s%n", s.getName(), s.getId());
        System.out.println(THIN);

        List<Double> grades = s.getGrades();
        if (grades.isEmpty()) {
            System.out.println("  No grades recorded yet.");
        } else {
            System.out.print("  Grades  : ");
            for (int i = 0; i < grades.size(); i++) {
                System.out.printf("%-6.1f", grades.get(i));
                if ((i + 1) % 10 == 0) System.out.print("\n            ");
            }
            System.out.println();
            System.out.printf("  Average : %.2f  |  Highest : %.1f  |  Lowest : %.1f%n",
                    s.getAverage(), s.getHighest(), s.getLowest());
            System.out.printf("  Grade   : %s       |  Status  : %s%n",
                    s.getLetterGrade(), s.getStatus());
        }
        System.out.println(THIN);
    }

    // ── Full class summary report ─────────────────────────────────────────────

    public void printSummaryReport(GradeService service) {
        List<Student> students = service.getAllStudents();

        System.out.println("\n" + DIVIDER);
        System.out.println("              STUDENT GRADE TRACKER — SUMMARY REPORT");
        System.out.println(DIVIDER);

        if (students.isEmpty()) {
            System.out.println("  No students in the system.");
            System.out.println(DIVIDER);
            return;
        }

        // Header
        System.out.printf("  %-6s  %-20s  %6s  %7s  %7s  %5s  %6s%n",
                "ID", "Name", "Grades", "Average", "Highest", "Grade", "Status");
        System.out.println(THIN);

        // Rows
        for (Student s : students) {
            if (s.getGradeCount() == 0) {
                System.out.printf("  %-6s  %-20s  %6s  %7s  %7s  %5s  %6s%n",
                        s.getId(), s.getName(), "0", "N/A", "N/A", "N/A", "N/A");
            } else {
                System.out.printf("  %-6s  %-20s  %6d  %7.2f  %7.1f  %5s  %6s%n",
                        s.getId(), s.getName(),
                        s.getGradeCount(), s.getAverage(),
                        s.getHighest(), s.getLetterGrade(), s.getStatus());
            }
        }

        System.out.println(THIN);

        // Class statistics
        System.out.printf("  Total Students : %d%n", students.size());
        System.out.printf("  Class Average  : %.2f%n", service.getClassAverage());

        Student top  = service.getTopStudent();
        Student low  = service.getLowestStudent();
        if (top != null) System.out.printf("  Top Performer  : %s (%.2f)%n", top.getName(), top.getAverage());
        if (low != null) System.out.printf("  Needs Support  : %s (%.2f)%n", low.getName(), low.getAverage());

        System.out.printf("  Pass / Fail    : %d / %d%n",
                service.getPassCount(), service.getFailCount());

        // Grade distribution
        System.out.println(THIN);
        System.out.println("  Grade Distribution:");
        for (Map.Entry<String, Long> e : service.getGradeDistribution().entrySet()) {
            System.out.printf("    %-15s : %d student(s)%n", e.getKey(), e.getValue());
        }

        // Ranking
        System.out.println(THIN);
        System.out.println("  Class Ranking (by average):");
        List<Student> ranked = service.getRankedStudents();
        for (int i = 0; i < ranked.size(); i++) {
            Student s = ranked.get(i);
            System.out.printf("    #%-3d  %-20s  %.2f  %s%n",
                    i + 1, s.getName(), s.getAverage(), s.getLetterGrade());
        }

        System.out.println(DIVIDER + "\n");
    }
}
