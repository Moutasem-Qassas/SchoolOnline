package com.bootcamp.onlineschool;

import com.bootcamp.onlineschool.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StudentRegistry Statistics Tests")
public class StudentRegistryStatisticsTest {

    private StudentRegistry registry;

    private static Student student(String id, String name, double gpa) {
        return new Student(id, name, name.toLowerCase() + "@school.edu", gpa, 20);
    }

    private static List<String> ids(List<Student> students) {
        return students.stream().map(Student::getStudentId).toList();
    }

    @BeforeEach
    public void setUp() {
        registry = new StudentRegistry();
    }

    private void addFiveStudents() {
        registry.addStudent(student("S1", "Ava", 4.0));
        registry.addStudent(student("S2", "Ben", 3.7));
        registry.addStudent(student("S3", "Cal", 3.0));
        registry.addStudent(student("S4", "Dan", 2.0));
        registry.addStudent(student("S5", "Eve", 0.5));
    }

    @Test
    @DisplayName("Should count students per grade with all grades present")
    public void testGpaDistribution() {
        addFiveStudents();

        Map<String, Integer> expected = Map.of("A", 2, "B", 1, "C", 1, "D", 0, "F", 1);
        assertEquals(expected, registry.getGpaDistribution());
        assertEquals(List.of("A", "B", "C", "D", "F"), List.copyOf(registry.getGpaDistribution().keySet()));
    }

    @Test
    @DisplayName("Should put boundary GPAs in the correct grade")
    public void testDistributionBoundaries() {
        registry.addStudent(student("S1", "Ava", 3.69));
        registry.addStudent(student("S2", "Ben", 1.0));
        registry.addStudent(student("S3", "Cal", 0.99));

        Map<String, Integer> result = registry.getGpaDistribution();
        assertEquals(1, result.get("B"));
        assertEquals(1, result.get("D"));
        assertEquals(1, result.get("F"));
    }

    @Test
    @DisplayName("Should return zero counts for empty registry")
    public void testDistributionEmpty() {
        assertTrue(registry.getGpaDistribution().values().stream().allMatch(count -> count == 0));
    }

    @Test
    @DisplayName("Should return top N students by GPA")
    public void testTopStudents() {
        addFiveStudents();
        assertEquals(List.of("S1", "S2"), ids(registry.getTopStudents(2)));
    }

    @Test
    @DisplayName("Should break GPA ties by name in top N")
    public void testTopStudentsWithTies() {
        registry.addStudent(student("S1", "Zed", 3.9));
        registry.addStudent(student("S2", "Amy", 3.9));
        assertEquals(List.of("S2"), ids(registry.getTopStudents(1)));
    }

    @Test
    @DisplayName("Should handle N larger than total, zero, and negative")
    public void testTopStudentsEdgeCases() {
        addFiveStudents();
        assertEquals(5, registry.getTopStudents(10).size());
        assertTrue(registry.getTopStudents(0).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> registry.getTopStudents(-1));
    }

    @Test
    @DisplayName("Should calculate 0th, 50th and 100th percentiles")
    public void testPercentiles() {
        addFiveStudents();
        assertEquals(5, registry.getStudentsByGpaPercentile(0).size());
        assertEquals(List.of("S1", "S2", "S3"), ids(registry.getStudentsByGpaPercentile(50)));
        assertEquals(List.of("S1"), ids(registry.getStudentsByGpaPercentile(100)));
    }

    @Test
    @DisplayName("Should handle empty registry, single student and invalid percentile")
    public void testPercentileEdgeCases() {
        assertTrue(registry.getStudentsByGpaPercentile(50).isEmpty());

        registry.addStudent(student("S1", "Ava", 3.0));
        assertEquals(List.of("S1"), ids(registry.getStudentsByGpaPercentile(90)));

        assertThrows(IllegalArgumentException.class, () -> registry.getStudentsByGpaPercentile(-1));
        assertThrows(IllegalArgumentException.class, () -> registry.getStudentsByGpaPercentile(101));
    }
}