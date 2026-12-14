package com.bootcamp.onlineschool.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("User Hierarchy Tests")
public class UserHierarchyTest {

    private Student student;
    private Teacher teacher;

    @BeforeEach
    public void setUp() {
        student = new Student("STU001", "Alice", "alice@school.edu", 20);
        teacher = new Teacher("TCH001", "Mr. Smith", "smith@school.edu", "Computer Science");
    }

    @Test
    @DisplayName("Should return the correct role through a User reference")
    public void testPolymorphicRole() {
        List<User> users = List.of(student, teacher);

        assertEquals("Student", users.get(0).getRole());
        assertEquals("Teacher", users.get(1).getRole());
    }

    @Test
    @DisplayName("Should inherit common fields from User")
    public void testInheritedFields() {
        assertEquals("STU001", student.getId());
        assertEquals("STU001", student.getStudentId());
        assertEquals("Mr. Smith", teacher.getName());
        assertEquals("smith@school.edu", teacher.getEmail());
    }

    @Test
    @DisplayName("Should include role in toString")
    public void testToStringIncludesRole() {
        assertTrue(teacher.toString().contains("Teacher"));
        assertTrue(student.toString().contains("STU001"));
    }

    @Test
    @DisplayName("Should not treat Student and Teacher with same id as equal")
    public void testEqualsAcrossTypes() {
        Teacher sameIdTeacher = new Teacher("STU001", "Alice", "alice@school.edu", "Math");
        assertNotEquals(student, sameIdTeacher);
    }

    @Test
    @DisplayName("Should keep Student-specific behavior")
    public void testStudentSpecificBehavior() {
        student.enrollInCourse(new Course("CS101", "Java", 3));
        assertEquals(3, student.getTotalCredits());
    }

    @Test
    @DisplayName("Should assign and remove teacher courses")
    public void testTeacherCourses() {
        assertTrue(teacher.assignCourse(new Course("CS101", "Java", 3)));
        assertFalse(teacher.assignCourse(new Course("CS101", "Java", 3)));
        assertEquals(1, teacher.getCoursesTaught().size());

        assertTrue(teacher.removeCourse("CS101"));
        assertFalse(teacher.removeCourse("CS101"));
        assertTrue(teacher.getCoursesTaught().isEmpty());
    }

    @Test
    @DisplayName("Should expose teacher department")
    public void testTeacherDepartment() {
        assertEquals("Computer Science", teacher.getDepartment());
        teacher.setDepartment("Math");
        assertEquals("Math", teacher.getDepartment());
    }
}