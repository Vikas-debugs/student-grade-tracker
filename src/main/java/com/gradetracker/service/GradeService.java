package com.gradetracker.service;

import com.gradetracker.model.Student;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages the collection of students and exposes class-wide statistics.
 */
public class GradeService {

    private final List<Student> students = new ArrayList<>();
    private int nextId = 1001;

    // ── CRUD ──────────────────────────────────────────────────────────────────

    public Student addStudent(String name) {
        String id = "S" + (nextId++);
        Student s = new Student(id, name);
        students.add(s);
        return s;
    }

    public boolean removeStudent(String id) {
        return students.removeIf(s -> s.getId().equalsIgnoreCase(id));
    }

    public Optional<Student> findById(String id) {
        return students.stream()
                .filter(s -> s.getId().equalsIgnoreCase(id))
                .findFirst();
    }

    public Optional<Student> findByName(String name) {
        return students.stream()
                .filter(s -> s.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(students);
    }

    public boolean hasStudents() {
        return !students.isEmpty();
    }

    // ── Class-wide statistics ─────────────────────────────────────────────────

    public double getClassAverage() {
        if (students.isEmpty()) return 0.0;
        double total = 0;
        int count = 0;
        for (Student s : students) {
            for (Double g : s.getGrades()) { total += g; count++; }
        }
        return count == 0 ? 0.0 : total / count;
    }

    public Student getTopStudent() {
        return students.stream()
                .filter(s -> s.getGradeCount() > 0)
                .max(Comparator.comparingDouble(Student::getAverage))
                .orElse(null);
    }

    public Student getLowestStudent() {
        return students.stream()
                .filter(s -> s.getGradeCount() > 0)
                .min(Comparator.comparingDouble(Student::getAverage))
                .orElse(null);
    }

    public long getPassCount() {
        return students.stream()
                .filter(s -> s.getGradeCount() > 0 && s.getAverage() >= 60)
                .count();
    }

    public long getFailCount() {
        return students.stream()
                .filter(s -> s.getGradeCount() > 0 && s.getAverage() < 60)
                .count();
    }

    /** Returns students sorted by average grade descending (class ranking). */
    public List<Student> getRankedStudents() {
        return students.stream()
                .filter(s -> s.getGradeCount() > 0)
                .sorted(Comparator.comparingDouble(Student::getAverage).reversed())
                .collect(Collectors.toList());
    }

    /** Grade distribution: count of A / B / C / D / F across all students. */
    public Map<String, Long> getGradeDistribution() {
        Map<String, Long> dist = new LinkedHashMap<>();
        dist.put("A (90-100)", students.stream().filter(s -> s.getAverage() >= 90).count());
        dist.put("B (80-89)",  students.stream().filter(s -> s.getAverage() >= 80 && s.getAverage() < 90).count());
        dist.put("C (70-79)",  students.stream().filter(s -> s.getAverage() >= 70 && s.getAverage() < 80).count());
        dist.put("D (60-69)",  students.stream().filter(s -> s.getAverage() >= 60 && s.getAverage() < 70).count());
        dist.put("F (0-59)",   students.stream().filter(s -> s.getGradeCount() > 0 && s.getAverage() < 60).count());
        return dist;
    }
}
