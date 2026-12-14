package com.bootcamp.onlineschool;

import com.bootcamp.onlineschool.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Parameterized tests for StudentRegistry
 */
@DisplayName("StudentRegistry Parameterized Tests")
public class StudentRegistryParameterizedTest {

    private StudentRegistry registry;

    @BeforeEach
    public void setUp() {
        registry = new StudentRegistry();
    }


    @ParameterizedTest(name = "[{index}] valid email: {0}")
    @DisplayName("Should accept valid email formats")
    @ValueSource(strings = {
            "alice@school.edu",
            "bob.smith@school.edu",
            "charlie_brown@school.edu",
            "dana-lee@school.edu",
            "eve123@school.edu",
            "frank@mail.school.edu",
            "grace@gmail.com",
            "henry@company.co.uk",
            "ivy+tag@school.edu",
            "JACK@SCHOOL.EDU"
    })
    void shouldAcceptValidEmail(String email) {
        Student student = new Student("STU001", "Test Student", email);

        assertTrue(student.isValidEmail());
        assertDoesNotThrow(() -> registry.addStudent(student));
        assertEquals(1, registry.getStudentCount());
    }

    @ParameterizedTest(name = "[{index}] invalid email: \"{0}\"")
    @DisplayName("Should reject invalid email formats")
    @ValueSource(strings = {
            "plainaddress",
            "missing-at-sign.edu",
            "student@school",
            "student@localhost",
            "no_at_or_dot",
            "",
            " ",
            "student.school.edu",
            "@nodot",
            "student@"
    })
    void shouldRejectInvalidEmail(String email) {
        Student student = new Student("STU001", "Test Student", email);

        assertFalse(student.isValidEmail());
        assertThrows(IllegalArgumentException.class, () -> registry.addStudent(student));
        assertEquals(0, registry.getStudentCount());
    }


    @ParameterizedTest(name = "[{index}] {1} has GPA {3}")
    @DisplayName("Should store and retrieve GPA boundary values")
    @CsvSource({
            "STU001, Alice Johnson,  alice@school.edu,   0.0",
            "STU002, Bob Smith,      bob@school.edu,     1.5",
            "STU003, Charlie Brown,  charlie@school.edu, 2.0",
            "STU004, Dana Lee,       dana@school.edu,    2.5",
            "STU005, Eve Adams,      eve@school.edu,     3.0",
            "STU006, Frank Moore,    frank@school.edu,   3.5",
            "STU007, Grace Hall,     grace@school.edu,   4.0"
    })
    void shouldAssignAndRetrieveGpa(String id, String name, String email, double gpa) {
        Student student = new Student(id, name, email, gpa);

        registry.addStudent(student);
        Student found = registry.findStudentById(id);

        assertNotNull(found);
        assertAll(
                () -> assertEquals(name, found.getName()),
                () -> assertEquals(email, found.getEmail()),
                () -> assertEquals(gpa, found.getGpa(), 1e-9)
        );
    }


    static Stream<Arguments> studentRecords() {
        return Stream.of(
                Arguments.of("STU101", "Adam Clark", "adam@school.edu", 3.2),
                Arguments.of("STU102", "Bella Diaz", "bella@school.edu", 3.8),
                Arguments.of("STU103", "Carl Evans", "carl@school.edu", 2.9),
                Arguments.of("STU104", "Dina Ford", "dina@school.edu", 3.5),
                Arguments.of("STU105", "Eli Grant", "eli@school.edu", 2.1),
                Arguments.of("STU106", "Fay Hayes", "fay@school.edu", 3.9),
                Arguments.of("STU107", "Gus Irwin", "gus@school.edu", 1.8),
                Arguments.of("STU108", "Hana James", "hana@school.edu", 3.0),
                Arguments.of("STU109", "Ian Kim", "ian@school.edu", 2.6),
                Arguments.of("STU110", "Jade Lopez", "jade@school.edu", 4.0),
                Arguments.of("STU111", "Kai Moore", "kai@school.edu", 3.3),
                Arguments.of("STU112", "Lena Nash", "lena@school.edu", 2.4),
                Arguments.of("STU113", "Max Owen", "max@school.edu", 3.7),
                Arguments.of("STU114", "Nora Price", "nora@school.edu", 1.2),
                Arguments.of("STU115", "Omar Quinn", "omar@school.edu", 3.6)
        );
    }

    private void addAllStudents() {
        studentRecords().forEach(args -> {
            Object[] a = args.get();
            registry.addStudent(new Student((String) a[0], (String) a[1], (String) a[2], (double) a[3]));
        });
    }

    @Test
    @DisplayName("Should add all 15 students and update registry state")
    void shouldAddAllStudents() {
        addAllStudents();

        assertEquals(15, registry.getStudentCount());
    }

    @ParameterizedTest(name = "[{index}] find {0} ({1})")
    @DisplayName("Should find each bulk-added student by ID")
    @MethodSource("studentRecords")
    void shouldFindEachStudentById(String id, String name, String email, double gpa) {
        addAllStudents();

        Student found = registry.findStudentById(id);

        assertNotNull(found);
        assertAll(
                () -> assertEquals(name, found.getName()),
                () -> assertEquals(email, found.getEmail()),
                () -> assertEquals(gpa, found.getGpa(), 1e-9)
        );
    }
}