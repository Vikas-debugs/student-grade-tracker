package com.gradetracker.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a student with their name, ID, and list of grades.
 */
public class Student {
    private String id;
    private String name;
    private List<Double> grades;

    public Student(String id, String name) {
        this.id = id;
        this.name = name;
        this.grades = new ArrayList<>();
    }

    // ── Grade operations ──────────────────────────────────────────────────────

    public void addGrade(double grade) {
        if (grade < 0 || grade > 100) {
            throw new IllegalArgumentException("Grade must be between 0 and 100.");
        }
        grades.add(grade);
    }

    public boolean removeGrade(int index) {
        if (index < 0 || index >= grades.size()) return false;
        grades.remove(index);
        return true;
    }

    // ── Statistics ────────────────────────────────────────────────────────────

    public double getAverage() {
        if (grades.isEmpty()) return 0.0;
        double sum = 0;
        for (double g : grades) sum += g;
        return sum / grades.size();
    }

    public double getHighest() {
        if (grades.isEmpty()) return 0.0;
        double max = Double.MIN_VALUE;
        for (double g : grades) if (g > max) max = g;
        return max;
    }

    public double getLowest() {
        if (grades.isEmpty()) return 0.0;
        double min = Double.MAX_VALUE;
        for (double g : grades) if (g < min) min = g;
        return min;
    }

    public String getLetterGrade() {
        double avg = getAverage();
        if (avg >= 90) return "A";
        if (avg >= 80) return "B";
        if (avg >= 70) return "C";
        if (avg >= 60) return "D";
        return "F";
    }

    public String getStatus() {
        return getAverage() >= 60 ? "PASS" : "FAIL";
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getId()           { return id; }
    public String getName()         { return name; }
    public void   setName(String n) { this.name = n; }
    public List<Double> getGrades() { return new ArrayList<>(grades); }
    public int    getGradeCount()   { return grades.size(); }

    @Override
    public String toString() {
        return String.format("Student[id=%s, name=%s, grades=%d, avg=%.2f]",
                id, name, grades.size(), getAverage());
    }
}
