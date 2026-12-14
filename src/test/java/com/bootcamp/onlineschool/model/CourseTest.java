package com.bootcamp.onlineschool.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Course Class Tests")
public class CourseTest {

    private Course course;

    @BeforeEach
    public void setUp() {
        course = new Course("CS101", "Intro to Java", 3);
    }

    @Test
    @DisplayName("Should create course with valid data")
    public void testCourseCreation() {
        assertEquals("CS101", course.getCourseId());
        assertEquals("Intro to Java", course.getName());
        assertEquals(3, course.getCredits());
    }

    @Test
    @DisplayName("Should reject non-positive credits")
    public void testInvalidCredits() {
        assertThrows(IllegalArgumentException.class, () -> new Course("CS102", "Bad", 0));
        assertThrows(IllegalArgumentException.class, () -> course.setCredits(-1));
        assertEquals(3, course.getCredits());
    }

    @Test
    @DisplayName("Should be equal when course IDs match")
    public void testEqualsAndHashCode() {
        Course sameId = new Course("CS101", "Different Name", 4);
        Course otherId = new Course("CS999", "Intro to Java", 3);

        assertEquals(course, sameId);
        assertEquals(course.hashCode(), sameId.hashCode());
        assertNotEquals(course, otherId);
    }

    @Test
    @DisplayName("Should include fields in toString")
    public void testToString() {
        String result = course.toString();
        assertTrue(result.contains("CS101"));
        assertTrue(result.contains("Intro to Java"));
        assertTrue(result.contains("3"));
    }
}