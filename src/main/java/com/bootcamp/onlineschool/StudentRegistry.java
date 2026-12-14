package com.bootcamp.onlineschool;

import com.bootcamp.onlineschool.model.Student;
import java.util.*;
import java.util.stream.Collectors;
import com.bootcamp.onlineschool.comparator.StudentGpaNameComparator;

/**
 * StudentRegistry class demonstrating:
 * - Collections (ArrayList, HashMap)
 * - Iteration (for-each, Iterator)
 * - Streams API
 * - Lambda expressions
 * - Sorting
 */
public class StudentRegistry {
    private List<Student> students;
    private Map<String, Student> studentMap;
    
    public StudentRegistry() {
        this.students = new ArrayList<>();
        this.studentMap = new HashMap<>();
    }
    
    /**
     * Add a student to the registry
     */
    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        if (!student.isValidEmail()) {
            throw new IllegalArgumentException("Invalid email format");
        }
        students.add(student);
        studentMap.put(student.getStudentId(), student);
    }
    
    /**
     * Remove a student by ID
     */
    public boolean removeStudent(String studentId) {
        Student student = studentMap.remove(studentId);
        if (student != null) {
            students.remove(student);
            return true;
        }
        return false;
    }
    
    /**
     * Find a student by ID
     */
    public Student findStudentById(String studentId) {
        return studentMap.get(studentId);
    }
    
    /**
     * Find students by name (partial match)
     */
    public List<Student> findStudentsByName(String name) {
        return students.stream()
                .filter(s -> s.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    /**
     * Finds a student by email, ignoring case.
     */
    public Student findStudentByEmail(String email) {
        if (email == null) {
            return null;
        }
        return students.stream()
                .filter(s -> email.equalsIgnoreCase(s.getEmail()))
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Get all students sorted by name
     */
    public List<Student> getAllStudentsSortedByName() {
        return students.stream()
                .sorted(Comparator.comparing(Student::getName))
                .collect(Collectors.toList());
    }
    
    /**
     * Get all students sorted by GPA (descending)
     */
    public List<Student> getAllStudentsSortedByGpa() {
        return students.stream()
                .sorted(Comparator.comparingDouble(Student::getGpa).reversed())
                .collect(Collectors.toList());
    }
    
    /**
     * Get students with GPA above threshold
     */
    public List<Student> getStudentsWithHighGpa(double threshold) {
        return students.stream()
                .filter(s -> s.getGpa() >= threshold)
                .collect(Collectors.toList());
    }

    public List<Student> findStudentsByGpaRange(double min, double max) {
        if (min > max) {
            throw new IllegalArgumentException("min must not be greater than max");
        }
        return students.stream()
                .filter(s -> s.getGpa() >= min && s.getGpa() <= max)
                .collect(Collectors.toList());
    }

    public List<Student> findStudentsByEmailDomain(String domain) {
        if (domain == null) {
            throw new IllegalArgumentException("Domain cannot be null");
        }
        String suffix = "@" + domain.toLowerCase(Locale.ROOT).replaceFirst("^@", "");
        return students.stream()
                .filter(s -> s.getEmail() != null
                        && s.getEmail().toLowerCase(Locale.ROOT).endsWith(suffix))
                .collect(Collectors.toList());
    }

    /**
     * Returns all students sorted with the given comparator.
     */
    public List<Student> getAllStudentsSorted(Comparator<Student> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null");
        }
        return students.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }
    
    /**
     * Display all students
     */
    public void displayAllStudents() {
        if (students.isEmpty()) {
            System.out.println("No students in registry");
            return;
        }
        students.forEach(System.out::println);
    }
    
    /**
     * Get total number of students
     */
    public int getStudentCount() {
        return students.size();
    }
    
    /**
     * Get average GPA
     */
    public double getAverageGpa() {
        if (students.isEmpty()) {
            return 0.0;
        }
        return students.stream()
                .mapToDouble(Student::getGpa)
                .average()
                .orElse(0.0);
    }
    
    /**
     * Clear all students
     */
    public void clear() {
        students.clear();
        studentMap.clear();
    }

    /**
     * Counts students per letter grade based on GPA.
     * A: 3.7+, B: 2.7+, C: 1.7+, D: 1.0+, F: below 1.0
     */
    public Map<String, Integer> getGpaDistribution() {
        Map<String, Integer> distribution = new LinkedHashMap<>();
        for (String grade : List.of("A", "B", "C", "D", "F")) {
            distribution.put(grade, 0);
        }
        students.forEach(s -> distribution.merge(letterGrade(s.getGpa()), 1, Integer::sum));
        return distribution;
    }

    private static String letterGrade(double gpa) {
        if (gpa >= 3.7) return "A";
        if (gpa >= 2.7) return "B";
        if (gpa >= 1.7) return "C";
        if (gpa >= 1.0) return "D";
        return "F";
    }

    /**
     * Returns the top N students by GPA; ties are broken by name.
     */
    public List<Student> getTopStudents(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n must not be negative");
        }
        return students.stream()
                .sorted(new StudentGpaNameComparator())
                .limit(n)
                .collect(Collectors.toList());
    }

    /**
     * Returns students whose GPA is at or above the given percentile (nearest-rank method).
     */
    public List<Student> getStudentsByGpaPercentile(double percentile) {
        if (percentile < 0 || percentile > 100) {
            throw new IllegalArgumentException("Percentile must be between 0 and 100");
        }
        if (students.isEmpty()) {
            return new ArrayList<>();
        }
        double[] sortedGpas = students.stream()
                .mapToDouble(Student::getGpa)
                .sorted()
                .toArray();
        int rank = Math.max(1, (int) Math.ceil(percentile / 100.0 * sortedGpas.length));
        double threshold = sortedGpas[rank - 1];
        return students.stream()
                .filter(s -> s.getGpa() >= threshold)
                .sorted(new StudentGpaNameComparator())
                .collect(Collectors.toList());
    }
}
