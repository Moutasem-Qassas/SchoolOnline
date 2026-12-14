package com.bootcamp.onlineschool.model;

import java.util.Locale;
import java.util.Objects;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Student class demonstrating:
 * - Encapsulation (private fields, public getters/setters)
 * - Constructor overloading
 * - toString() method
 * - equals() and hashCode() methods
 */
public class Student {
    private String studentId;
    private String name;
    private String email;
    private double gpa;
    private int age;
    private final List<Course> enrolledCourses = new ArrayList<>();
    
    // Constructor with required fields
    public Student(String studentId, String name, String email, int age) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.gpa = 0.0;
        this.age = validateAge(age);
    }
    
    // Constructor with all fields
    public Student(String studentId, String name, String email, double gpa, int age) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.gpa = gpa;
        this.age = validateAge(age);
    }
    
    // Getters and Setters
    public String getStudentId() {
        return studentId;
    }
    
    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public double getGpa() {
        return gpa;
    }
    
    public void setGpa(double gpa) {
        if (gpa >= 0.0 && gpa <= 4.0) {
            this.gpa = gpa;
        } else {
            throw new IllegalArgumentException("GPA must be between 0.0 and 4.0");
        }
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = validateAge(age);
    }

    public boolean enrollInCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        if (enrolledCourses.contains(course)) {
            return false;
        }
        return enrolledCourses.add(course);
    }

    public boolean dropCourse(String courseId) {
        return enrolledCourses.removeIf(c -> c.getCourseId().equals(courseId));
    }

    public List<Course> getEnrolledCourses() {
        return Collections.unmodifiableList(enrolledCourses);
    }

    public int getTotalCredits() {
        return enrolledCourses.stream()
                .mapToInt(Course::getCredits)
                .sum();
    }

    public double calculateGpa(Map<Course, String> grades) {
        if (grades == null) {
            throw new IllegalArgumentException("Grades cannot be null");
        }
        double totalPoints = 0.0;
        int totalCredits = 0;
        for (Map.Entry<Course, String> entry : grades.entrySet()) {
            int credits = entry.getKey().getCredits();
            totalPoints += gradePoints(entry.getValue()) * credits;
            totalCredits += credits;
        }
        double newGpa = totalCredits == 0 ? 0.0 : totalPoints / totalCredits;
        setGpa(newGpa);
        return newGpa;
    }

    private static double gradePoints(String grade) {
        if (grade == null) {
            throw new IllegalArgumentException("Grade cannot be null");
        }
        return switch (grade.trim().toUpperCase(Locale.ROOT)) {
            case "A" -> 4.0;
            case "B" -> 3.0;
            case "C" -> 2.0;
            case "D" -> 1.0;
            case "F" -> 0.0;
            default -> throw new IllegalArgumentException("Invalid grade: " + grade);
        };
    }

    private static int validateAge(int age) {
        if (age < 16 || age > 100) {
            throw new IllegalArgumentException("Age must be between 16 and 100");
        }
        return age;
    }

    // Validate email format
    public boolean isValidEmail() {
        return email != null
                && email.contains("@")
                && email.contains(".")
                && email.toLowerCase(Locale.ROOT).endsWith("@school.edu");
    }
    
    @Override
    public String toString() {
        return String.format("Student{id='%s', name='%s', email='%s', gpa=%.2f, age=%d}",
                studentId, name, email, gpa, age);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return Objects.equals(studentId, student.studentId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }
}
