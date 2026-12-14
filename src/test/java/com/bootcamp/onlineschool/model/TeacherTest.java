package com.bootcamp.onlineschool.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Teacher class, organized with nested test classes.
 */
@DisplayName("Teacher Class Tests")
public class TeacherTest {

    private Teacher teacher;
    private Course java;
    private Course math;

    @BeforeEach
    public void setUp() {
        teacher = new Teacher("T001", "Dr. Smith", "smith@school.edu", "Computer Science", 3);
        java = new Course("CS101", "Introduction to Java", 3, "Dr. Smith", 30);
        math = new Course("MA201", "Calculus", 4, "Dr. Smith", 25);
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should create teacher with all fields set")
        void shouldCreateTeacherWithValidData() {
            assertAll(
                    () -> assertEquals("T001", teacher.getId()),
                    () -> assertEquals("Dr. Smith", teacher.getName()),
                    () -> assertEquals("smith@school.edu", teacher.getEmail()),
                    () -> assertEquals("Computer Science", teacher.getDepartment()),
                    () -> assertEquals(3, teacher.getYearsOfExperience())
            );
        }

        @Test
        @DisplayName("Should start with no courses")
        void shouldStartWithNoCourses() {
            assertEquals(0, teacher.getCourseCount());
            assertTrue(teacher.getCourses().isEmpty());
        }

        @Test
        @DisplayName("Should accept zero years of experience")
        void shouldAcceptZeroYears() {
            Teacher newTeacher = new Teacher("T002", "New Hire", "new@school.edu", "Math", 0);
            assertEquals(0, newTeacher.getYearsOfExperience());
        }

        @Test
        @DisplayName("Should reject negative years of experience")
        void shouldRejectNegativeYears() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Teacher("T003", "Bad", "bad@school.edu", "Math", -1));
        }

        @Test
        @DisplayName("Should reject email without @")
        void shouldRejectInvalidEmailInConstructor() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Teacher("T004", "Bad", "bad.school.edu", "Math", 2));
        }
    }

    @Nested
    @DisplayName("Course Management Tests")
    class CourseManagementTests {

        @Test
        @DisplayName("Should add a course")
        void shouldAddCourse() {
            assertTrue(teacher.addCourse(java));
            assertEquals(1, teacher.getCourseCount());
        }

        @Test
        @DisplayName("Should add multiple courses")
        void shouldAddMultipleCourses() {
            teacher.addCourse(java);
            teacher.addCourse(math);
            assertEquals(2, teacher.getCourseCount());
        }

        @Test
        @DisplayName("Should not add the same course twice")
        void shouldNotAddDuplicateCourse() {
            teacher.addCourse(java);
            assertFalse(teacher.addCourse(java));
            assertEquals(1, teacher.getCourseCount());
        }

        @Test
        @DisplayName("Should remove a course")
        void shouldRemoveCourse() {
            teacher.addCourse(java);
            assertTrue(teacher.removeCourse(java));
            assertEquals(0, teacher.getCourseCount());
        }

        @Test
        @DisplayName("Should return false when removing a course not taught")
        void shouldNotRemoveMissingCourse() {
            assertFalse(teacher.removeCourse(math));
        }

        @Test
        @DisplayName("Should reject null course and keep course list read-only")
        void shouldRejectNullAndProtectList() {
            assertThrows(IllegalArgumentException.class, () -> teacher.addCourse(null));
            assertThrows(UnsupportedOperationException.class, () -> teacher.getCourses().add(java));
        }
    }

    @Nested
    @DisplayName("Experience Tests")
    class ExperienceTests {

        @Test
        @DisplayName("Should not be experienced below 5 years")
        void shouldNotBeExperiencedBelowThreshold() {
            assertFalse(teacher.isExperienced());
        }

        @Test
        @DisplayName("Should be experienced at exactly 5 years")
        void shouldBeExperiencedAtThreshold() {
            teacher.setYearsOfExperience(5);
            assertTrue(teacher.isExperienced());
        }

        @Test
        @DisplayName("Should not be experienced at 4 years")
        void shouldNotBeExperiencedJustBelowThreshold() {
            teacher.setYearsOfExperience(4);
            assertFalse(teacher.isExperienced());
        }

        @Test
        @DisplayName("Should be experienced well above 5 years")
        void shouldBeExperiencedAboveThreshold() {
            teacher.setYearsOfExperience(20);
            assertTrue(teacher.isExperienced());
        }
    }

    @Nested
    @DisplayName("Validation Tests")
    class ValidationTests {

        @Test
        @DisplayName("Should reject null email")
        void shouldRejectNullEmail() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Teacher("T005", "Bad", null, "Math", 2));
        }

        @Test
        @DisplayName("Should reject invalid email in setter and keep old email")
        void shouldRejectInvalidEmailInSetter() {
            assertThrows(IllegalArgumentException.class, () -> teacher.setEmail("no-at-sign"));
            assertEquals("smith@school.edu", teacher.getEmail());
        }

        @Test
        @DisplayName("Should reject negative years in setter and keep old value")
        void shouldRejectNegativeYearsInSetter() {
            assertThrows(IllegalArgumentException.class, () -> teacher.setYearsOfExperience(-5));
            assertEquals(3, teacher.getYearsOfExperience());
        }

        @Test
        @DisplayName("Should reject blank id")
        void shouldRejectBlankId() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Teacher(" ", "Bad", "bad@school.edu", "Math", 2));
        }

        @Test
        @DisplayName("Should reject null name")
        void shouldRejectNullName() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Teacher("T006", null, "bad@school.edu", "Math", 2));
        }
    }
}