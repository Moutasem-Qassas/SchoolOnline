package com.bootcamp.onlineschool.comparator;

import com.bootcamp.onlineschool.StudentRegistry;
import com.bootcamp.onlineschool.model.Student;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Student Comparator Tests")
public class StudentComparatorsTest {

    private static Student student(String id, String name, String email, double gpa) {
        return new Student(id, name, email, gpa, 20);
    }

    private static List<String> ids(List<Student> students) {
        return students.stream().map(Student::getStudentId).toList();
    }

    @Test
    @DisplayName("Should sort by name ignoring case")
    public void testNameComparator() {
        List<Student> list = new ArrayList<>(List.of(
                student("S1", "charlie", "c@school.edu", 3.0),
                student("S2", "Alice", "a@school.edu", 3.0),
                student("S3", "bob", "b@school.edu", 3.0)));

        list.sort(new StudentNameComparator());

        assertEquals(List.of("S2", "S3", "S1"), ids(list));
    }

    @Test
    @DisplayName("Should sort by GPA descending then name ascending on ties")
    public void testGpaNameComparatorTieBreak() {
        List<Student> list = new ArrayList<>(List.of(
                student("S1", "Zed", "z@school.edu", 3.5),
                student("S2", "Amy", "a@school.edu", 3.5),
                student("S3", "Bob", "b@school.edu", 3.9)));

        list.sort(new StudentGpaNameComparator());

        assertEquals(List.of("S3", "S2", "S1"), ids(list));
    }

    @Test
    @DisplayName("Should sort by email domain then name")
    public void testEmailDomainComparator() {
        List<Student> list = new ArrayList<>(List.of(
                student("S1", "Bob", "bob@school.edu", 3.0),
                student("S2", "Amy", "amy@gmail.com", 3.0),
                student("S3", "Abe", "abe@school.edu", 3.0)));

        list.sort(new StudentEmailDomainComparator());

        assertEquals(List.of("S2", "S3", "S1"), ids(list));
    }

    @Test
    @DisplayName("Should sort null names and emails last")
    public void testNullHandling() {
        Student noName = student("S1", null, "x@school.edu", 3.0);
        Student named = student("S2", "Amy", "a@school.edu", 3.0);
        List<Student> byName = new ArrayList<>(List.of(noName, named));
        byName.sort(new StudentNameComparator());
        assertEquals(List.of("S2", "S1"), ids(byName));

        Student noEmail = student("S3", "Abe", null, 3.0);
        List<Student> byDomain = new ArrayList<>(List.of(noEmail, named));
        byDomain.sort(new StudentEmailDomainComparator());
        assertEquals(List.of("S2", "S3"), ids(byDomain));
    }

    @Test
    @DisplayName("Should handle empty and single-element lists")
    public void testEmptyAndSingle() {
        List<Student> empty = new ArrayList<>();
        empty.sort(new StudentGpaNameComparator());
        assertTrue(empty.isEmpty());

        List<Student> single = new ArrayList<>(List.of(student("S1", "Amy", "a@school.edu", 3.0)));
        single.sort(new StudentGpaNameComparator());
        assertEquals(List.of("S1"), ids(single));
    }

    @Test
    @DisplayName("Registry should sort with any comparator and reject null")
    public void testRegistrySorted() {
        StudentRegistry registry = new StudentRegistry();
        registry.addStudent(student("S1", "Zed", "z@school.edu", 3.5));
        registry.addStudent(student("S2", "Amy", "a@school.edu", 3.9));

        assertEquals(List.of("S2", "S1"), ids(registry.getAllStudentsSorted(new StudentNameComparator())));
        assertThrows(IllegalArgumentException.class, () -> registry.getAllStudentsSorted(null));
    }
}