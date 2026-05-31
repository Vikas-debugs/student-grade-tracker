package com.gradetracker;

import com.gradetracker.model.Student;
import com.gradetracker.service.GradeService;

/**
 * Lightweight self-contained tests (no JUnit needed — pure Java assertions).
 * Run the same way as Main:
 *   javac -d out $(find src -name "*.java")
 *   java  -cp out com.gradetracker.GradeTrackerTest
 */
public class GradeTrackerTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testStudentGradeStats();
        testLetterGrades();
        testPassFail();
        testRemoveGrade();
        testInvalidGrade();
        testGradeService();
        testClassStatistics();
        testGradeDistribution();

        System.out.printf("%n═══════════════════════════════%n");
        System.out.printf("  Tests passed : %d%n", passed);
        System.out.printf("  Tests failed : %d%n", failed);
        System.out.printf("═══════════════════════════════%n");
        if (failed > 0) System.exit(1);
    }

    // ── Test cases ────────────────────────────────────────────────────────────

    static void testStudentGradeStats() {
        Student s = new Student("S001", "Alice");
        s.addGrade(90); s.addGrade(80); s.addGrade(70);
        assertEqual("Average",  80.0, s.getAverage());
        assertEqual("Highest",  90.0, s.getHighest());
        assertEqual("Lowest",   70.0, s.getLowest());
    }

    static void testLetterGrades() {
        assertLetterGrade(95, "A");
        assertLetterGrade(85, "B");
        assertLetterGrade(75, "C");
        assertLetterGrade(65, "D");
        assertLetterGrade(50, "F");
    }

    static void testPassFail() {
        Student pass = new Student("S002", "Bob");
        pass.addGrade(70);
        assertEqual("Pass status", "PASS", pass.getStatus());

        Student fail = new Student("S003", "Carol");
        fail.addGrade(55);
        assertEqual("Fail status", "FAIL", fail.getStatus());
    }

    static void testRemoveGrade() {
        Student s = new Student("S004", "Dave");
        s.addGrade(80); s.addGrade(90); s.addGrade(70);
        assertEqual("Grade count before", 3, s.getGradeCount());
        assertTrue("Remove valid",   s.removeGrade(1));   // remove 90
        assertTrue("Remove invalid", !s.removeGrade(99)); // out of bounds
        assertEqual("Grade count after", 2, s.getGradeCount());
        assertEqual("Average after", 75.0, s.getAverage()); // (80+70)/2
    }

    static void testInvalidGrade() {
        Student s = new Student("S005", "Eve");
        try {
            s.addGrade(150);
            fail("Expected exception for grade > 100");
        } catch (IllegalArgumentException e) {
            pass("Exception thrown for grade > 100");
        }
        try {
            s.addGrade(-5);
            fail("Expected exception for negative grade");
        } catch (IllegalArgumentException e) {
            pass("Exception thrown for negative grade");
        }
    }

    static void testGradeService() {
        GradeService svc = new GradeService();
        Student a = svc.addStudent("Alice");
        Student b = svc.addStudent("Bob");
        assertEqual("Student count", 2, svc.getAllStudents().size());
        assertTrue("Find by ID", svc.findById(a.getId()).isPresent());
        assertTrue("Find by name", svc.findByName("Bob").isPresent());
        svc.removeStudent(b.getId());
        assertEqual("After remove", 1, svc.getAllStudents().size());
    }

    static void testClassStatistics() {
        GradeService svc = new GradeService();
        Student a = svc.addStudent("Alice"); a.addGrade(90); a.addGrade(92);
        Student b = svc.addStudent("Bob");   b.addGrade(60); b.addGrade(62);

        assertTrue("Top student is Alice", svc.getTopStudent().getName().equals("Alice"));
        assertTrue("Low student is Bob",   svc.getLowestStudent().getName().equals("Bob"));
        assertEqual("Pass count", 2L, svc.getPassCount());
        assertEqual("Fail count", 0L, svc.getFailCount());
    }

    static void testGradeDistribution() {
        GradeService svc = new GradeService();
        Student a = svc.addStudent("A"); a.addGrade(95); // A
        Student b = svc.addStudent("B"); b.addGrade(85); // B
        Student c = svc.addStudent("C"); c.addGrade(40); // F

        var dist = svc.getGradeDistribution();
        assertEqual("A-grade count", (Object) 1L, dist.get("A (90-100)"));
        assertEqual("B-grade count", (Object) 1L, dist.get("B (80-89)"));
        assertEqual("F-grade count", (Object) 1L, dist.get("F (0-59)"));
    }

    // ── Assertion helpers ─────────────────────────────────────────────────────

    static void assertEqual(String label, Object expected, Object actual) {
        if (expected.equals(actual)) {
            pass(label + " = " + expected);
        } else {
            fail(label + ": expected " + expected + " but got " + actual);
        }
    }

    static void assertEqual(String label, double expected, double actual) {
        if (Math.abs(expected - actual) < 0.001) {
            pass(label + " = " + expected);
        } else {
            fail(label + ": expected " + expected + " but got " + actual);
        }
    }

    static void assertTrue(String label, boolean condition) {
        if (condition) pass(label); else fail(label + " (was false)");
    }

    static void assertLetterGrade(double score, String expected) {
        Student s = new Student("T", "Test");
        s.addGrade(score);
        assertEqual("Letter grade for " + score, expected, s.getLetterGrade());
    }

    static void pass(String msg) {
        passed++;
        System.out.println("  ✔  " + msg);
    }

    static void fail(String msg) {
        failed++;
        System.out.println("  ✘  FAIL: " + msg);
    }
}
