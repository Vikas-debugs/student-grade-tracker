package com.gradetracker;

import com.gradetracker.ui.ConsoleUI;

/**
 * Entry point for the Student Grade Tracker application.
 *
 * Run:
 *   javac -d out $(find src -name "*.java")
 *   java  -cp out com.gradetracker.Main
 */
public class Main {
    public static void main(String[] args) {
        new ConsoleUI().start();
    }
}
