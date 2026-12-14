package com.bootcamp.onlineschool.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;

/**
 * JUnit tests for Student class
 * Demonstrates:
 * - Test setup with @BeforeEach
 * - Assertions (assertEquals, assertTrue, assertThrows, etc.)
 * - Test naming conventions
 * - Test organization
 */
@DisplayName("Student Class Tests")
public class StudentTest {
    
    private Student student;
    
    @BeforeEach
    public void setUp() {
        student = new Student("STU001", "John Doe", "john@school.edu", 35);
    }
    
    @Test
    @DisplayName("Should create student with valid data")
    public void testStudentCreation() {
        assertNotNull(student);
        assertEquals("STU001", student.getStudentId());
        assertEquals("John Doe", student.getName());
        assertEquals("john@school.edu", student.getEmail());
        assertEquals(0.0, student.getGpa());
    }
    
    @Test
    @DisplayName("Should validate email format")
    public void testEmailValidation() {
        assertTrue(student.isValidEmail());
        
        Student invalidStudent = new Student("STU002", "Jane Doe", "invalid-email", 20);
        assertFalse(invalidStudent.isValidEmail());
    }
    
    @Test
    @DisplayName("Should set and get GPA correctly")
    public void testGpaSetterGetter() {
        student.setGpa(3.5);
        assertEquals(3.5, student.getGpa());
        
        student.setGpa(4.0);
        assertEquals(4.0, student.getGpa());
        
        student.setGpa(0.0);
        assertEquals(0.0, student.getGpa());
    }
    
    @Test
    @DisplayName("Should throw exception for invalid GPA")
    public void testInvalidGpa() {
        assertThrows(IllegalArgumentException.class, () -> student.setGpa(4.5));
        assertThrows(IllegalArgumentException.class, () -> student.setGpa(-1.0));
    }
    
    @Test
    @DisplayName("Should update student information")
    public void testUpdateStudentInfo() {
        student.setName("Jane Doe");
        student.setEmail("jane@school.edu");
        
        assertEquals("Jane Doe", student.getName());
        assertEquals("jane@school.edu", student.getEmail());
    }
    
    @Test
    @DisplayName("Should generate correct toString representation")
    public void testToString() {
        student.setGpa(3.8);
        String result = student.toString();
        
        assertTrue(result.contains("STU001"));
        assertTrue(result.contains("John Doe"));
        assertTrue(result.contains("john@school.edu"));
        assertTrue(result.contains("3.80"));
    }
    
    @Test
    @DisplayName("Should compare students by ID")
    public void testEqualsAndHashCode() {
        Student student2 = new Student("STU001", "Different Name", "different@school.edu",22);
        Student student3 = new Student("STU002", "John Doe", "john@school.edu", 22);
        
        assertEquals(student, student2);
        assertNotEquals(student, student3);
        assertEquals(student.hashCode(), student2.hashCode());
    }

    @Test
    @DisplayName("Should accept valid ages at boundaries and middle")
    public void testValidAges() {
        assertEquals(16, new Student("STU010", "Min Age", "min@school.edu", 16).getAge());
        assertEquals(50, new Student("STU011", "Mid Age", "mid@school.edu", 50).getAge());
        assertEquals(100, new Student("STU012", "Max Age", "max@school.edu", 100).getAge());
    }

    @Test
    @DisplayName("Should reject invalid ages in constructor")
    public void testInvalidAgeInConstructor() {
        assertThrows(IllegalArgumentException.class,
                () -> new Student("STU013", "Too Young", "young@school.edu", 15));
        assertThrows(IllegalArgumentException.class,
                () -> new Student("STU014", "Too Old", "old@school.edu", 101));
        assertThrows(IllegalArgumentException.class,
                () -> new Student("STU015", "Negative", "neg@school.edu", -5));
    }

    @Test
    @DisplayName("Should reject invalid ages in GPA constructor")
    public void testInvalidAgeInGpaConstructor() {
        assertThrows(IllegalArgumentException.class,
                () -> new Student("STU016", "Too Young", "young@school.edu", 3.0, 15));
    }

    @Test
    @DisplayName("Should update age through setter")
    public void testAgeSetter() {
        student.setAge(16);
        assertEquals(16, student.getAge());

        student.setAge(100);
        assertEquals(100, student.getAge());
    }

    @Test
    @DisplayName("Should reject invalid age in setter and keep previous age")
    public void testInvalidAgeInSetter() {
        assertThrows(IllegalArgumentException.class, () -> student.setAge(15));
        assertThrows(IllegalArgumentException.class, () -> student.setAge(101));
        assertThrows(IllegalArgumentException.class, () -> student.setAge(-5));

        assertEquals(35, student.getAge());
    }

    @Test
    @DisplayName("Should accept school.edu emails")
    public void testValidSchoolEmails() {
        assertTrue(new Student("STU020", "A", "student@school.edu", 20).isValidEmail());
        assertTrue(new Student("STU021", "B", "john.doe@school.edu", 20).isValidEmail());
        assertTrue(new Student("STU022", "C", "JOHN@SCHOOL.EDU", 20).isValidEmail());
    }

    @Test
    @DisplayName("Should reject emails outside school.edu")
    public void testInvalidSchoolEmails() {
        assertFalse(new Student("STU023", "D", "student@gmail.com", 20).isValidEmail());
        assertFalse(new Student("STU024", "E", "student@school.com", 20).isValidEmail());
        assertFalse(new Student("STU025", "F", "invalid", 20).isValidEmail());
        assertFalse(new Student("STU026", "G", "x@notschool.edu", 20).isValidEmail());
    }

    @Test
    @DisplayName("Should enroll in course and sum credits")
    public void testEnrollAndTotalCredits() {
        assertTrue(student.enrollInCourse(new Course("CS101", "Java", 3)));
        assertTrue(student.enrollInCourse(new Course("MA201", "Math", 4)));

        assertEquals(2, student.getEnrolledCourses().size());
        assertEquals(7, student.getTotalCredits());
    }

    @Test
    @DisplayName("Should prevent duplicate enrollment")
    public void testDuplicateEnrollment() {
        student.enrollInCourse(new Course("CS101", "Java", 3));

        assertFalse(student.enrollInCourse(new Course("CS101", "Java", 3)));
        assertEquals(1, student.getEnrolledCourses().size());
    }

    @Test
    @DisplayName("Should drop enrolled course")
    public void testDropCourse() {
        student.enrollInCourse(new Course("CS101", "Java", 3));

        assertTrue(student.dropCourse("CS101"));
        assertTrue(student.getEnrolledCourses().isEmpty());
        assertEquals(0, student.getTotalCredits());
    }

    @Test
    @DisplayName("Should return false when dropping non-enrolled course")
    public void testDropNonExistentCourse() {
        assertFalse(student.dropCourse("XX999"));
    }

    @Test
    @DisplayName("Should not allow modifying enrolled courses list directly")
    public void testEnrolledCoursesIsReadOnly() {
        assertThrows(UnsupportedOperationException.class,
                () -> student.getEnrolledCourses().add(new Course("CS101", "Java", 3)));
    }

    @Test
    @DisplayName("Should calculate perfect GPA with all A grades")
    public void testPerfectGpa() {
        Map<Course, String> grades = Map.of(
                new Course("CS101", "Java", 3), "A",
                new Course("MA201", "Math", 4), "A");

        assertEquals(4.0, student.calculateGpa(grades), 1e-9);
        assertEquals(4.0, student.getGpa(), 1e-9);
    }

    @Test
    @DisplayName("Should calculate weighted GPA for mixed grades")
    public void testMixedGradesGpa() {
        // A in 3 credits = 12 points, C in 4 credits = 8 points -> 20 / 7
        Map<Course, String> grades = Map.of(
                new Course("CS101", "Java", 3), "A",
                new Course("MA201", "Math", 4), "C");

        assertEquals(20.0 / 7, student.calculateGpa(grades), 1e-9);
    }

    @Test
    @DisplayName("Should weight grades by course credits")
    public void testDifferentCreditValues() {
        // F in 1 credit = 0 points, A in 3 credits = 12 points -> 12 / 4 = 3.0
        Map<Course, String> grades = Map.of(
                new Course("PE100", "Sports", 1), "F",
                new Course("CS101", "Java", 3), "A");

        assertEquals(3.0, student.calculateGpa(grades), 1e-9);
    }

    @Test
    @DisplayName("Should reject invalid grade and keep previous GPA")
    public void testInvalidGrade() {
        student.setGpa(2.5);
        Map<Course, String> grades = Map.of(
                new Course("CS101", "Java", 3), "A",
                new Course("MA201", "Math", 4), "Z");

        assertThrows(IllegalArgumentException.class, () -> student.calculateGpa(grades));
        assertEquals(2.5, student.getGpa(), 1e-9);
    }

    @Test
    @DisplayName("Should return 0.0 for empty grade map")
    public void testEmptyGrades() {
        assertEquals(0.0, student.calculateGpa(Map.of()), 1e-9);
    }
}
