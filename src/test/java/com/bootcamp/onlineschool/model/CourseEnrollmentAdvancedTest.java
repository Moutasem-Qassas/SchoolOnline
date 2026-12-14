package com.bootcamp.onlineschool.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntConsumer;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Advanced enrollment tests: capacity, FIFO waitlist and repeated/concurrent scenarios.
 */
@DisplayName("Course Enrollment Advanced Tests")
public class CourseEnrollmentAdvancedTest {

    private static final int CAPACITY = 3;

    private Course course;

    @BeforeEach
    public void setUp() {
        course = new Course("CS101", "Introduction to Java", 3, "Dr. Smith", CAPACITY);
    }

    private static Student student(int n) {
        return new Student("S" + n, "Student " + n, "s" + n + "@school.edu");
    }

    private void fillCourse() {
        for (int i = 1; i <= CAPACITY; i++) {
            assertTrue(course.enroll(student(i)));
        }
    }

    /** Starts all tasks at the same moment and waits for them to finish. */
    private static void runConcurrently(int threads, IntConsumer task) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        for (int i = 0; i < threads; i++) {
            int n = i;
            pool.submit(() -> {
                try {
                    start.await();
                    task.accept(n);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }
        start.countDown();
        assertTrue(done.await(5, TimeUnit.SECONDS), "tasks did not finish in time");
        pool.shutdown();
    }

    @Nested
    @DisplayName("Capacity Tests")
    class CapacityTests {

        @Test
        @DisplayName("Should default capacity to 30")
        void shouldDefaultCapacityTo30() {
            Course defaultCourse = new Course("CS200", "Data Structures", 4, "Dr. Lee");
            assertEquals(Course.DEFAULT_MAX_CAPACITY, defaultCourse.getMaxStudents());
            assertEquals(30, defaultCourse.getAvailableSeats());
        }

        @Test
        @DisplayName("Should enroll students up to capacity")
        void shouldEnrollUpToCapacity() {
            fillCourse();
            assertEquals(CAPACITY, course.getEnrolledStudents());
            assertEquals(CAPACITY, course.getRoster().size());
        }

        @Test
        @DisplayName("Should reject enrollment beyond capacity")
        void shouldRejectBeyondCapacity() {
            fillCourse();
            assertFalse(course.enroll(student(99)));
            assertEquals(CAPACITY, course.getEnrolledStudents());
        }

        @Test
        @DisplayName("Should decrease available seats with each enrollment")
        void shouldDecreaseAvailableSeats() {
            assertEquals(3, course.getAvailableSeats());
            course.enroll(student(1));
            assertEquals(2, course.getAvailableSeats());
            course.enroll(student(2));
            assertEquals(1, course.getAvailableSeats());
        }

        @Test
        @DisplayName("Should not be full when empty")
        void shouldNotBeFullWhenEmpty() {
            assertFalse(course.isFull());
        }

        @Test
        @DisplayName("Should be full with zero seats at capacity")
        void shouldBeFullAtCapacity() {
            fillCourse();
            assertTrue(course.isFull());
            assertEquals(0, course.getAvailableSeats());
        }

        @Test
        @DisplayName("Should not enroll the same student twice")
        void shouldNotEnrollDuplicate() {
            assertTrue(course.enroll(student(1)));
            assertFalse(course.enroll(student(1)));
            assertEquals(1, course.getEnrolledStudents());
        }

        @Test
        @DisplayName("Should reject null student")
        void shouldRejectNullStudent() {
            assertThrows(IllegalArgumentException.class, () -> course.enroll(null));
        }
    }

    @Nested
    @DisplayName("Waitlist Tests")
    class WaitlistTests {

        @Test
        @DisplayName("Should add to waitlist when course is full")
        void shouldAddToWaitlistWhenFull() {
            fillCourse();
            assertTrue(course.addToWaitlist(student(4)));
            assertEquals(1, course.getWaitlistSize());
        }

        @Test
        @DisplayName("Should not waitlist when seats are available")
        void shouldNotWaitlistWhenSeatsAvailable() {
            assertFalse(course.addToWaitlist(student(1)));
            assertEquals(0, course.getWaitlistSize());
        }

        @Test
        @DisplayName("Should keep waitlist in FIFO order")
        void shouldKeepFifoOrder() {
            fillCourse();
            course.addToWaitlist(student(4));
            course.addToWaitlist(student(5));
            course.addToWaitlist(student(6));

            assertEquals(List.of(student(4), student(5), student(6)), course.getWaitlist());
        }

        @Test
        @DisplayName("Should move first waitlisted student to enrolled when a seat frees up")
        void shouldPromoteFromWaitlist() {
            fillCourse();
            course.addToWaitlist(student(4));
            course.addToWaitlist(student(5));

            assertTrue(course.drop(student(1)));

            assertAll(
                    () -> assertTrue(course.getRoster().contains(student(4))),
                    () -> assertEquals(List.of(student(5)), course.getWaitlist()),
                    () -> assertEquals(CAPACITY, course.getEnrolledStudents()),
                    () -> assertTrue(course.isFull())
            );
        }

        @Test
        @DisplayName("Should enforce waitlist capacity limit")
        void shouldEnforceWaitlistLimit() {
            fillCourse();
            for (int i = 0; i < Course.MAX_WAITLIST_SIZE; i++) {
                assertTrue(course.addToWaitlist(student(100 + i)));
            }
            assertFalse(course.addToWaitlist(student(999)));
            assertEquals(Course.MAX_WAITLIST_SIZE, course.getWaitlistSize());
        }

        @Test
        @DisplayName("Should reject duplicate waitlist entries and enrolled students")
        void shouldRejectDuplicates() {
            fillCourse();
            assertTrue(course.addToWaitlist(student(4)));
            assertFalse(course.addToWaitlist(student(4)));
            assertFalse(course.addToWaitlist(student(1)));
            assertEquals(1, course.getWaitlistSize());
        }

        @Test
        @DisplayName("Should remove from waitlist without changing enrollment")
        void shouldDropFromWaitlist() {
            fillCourse();
            course.addToWaitlist(student(4));

            assertTrue(course.drop(student(4)));
            assertEquals(0, course.getWaitlistSize());
            assertEquals(CAPACITY, course.getEnrolledStudents());
        }
    }

    @Nested
    @DisplayName("Repeated Enrollment Tests")
    class RepeatedEnrollmentTests {

        @RepeatedTest(value = 10, name = "{displayName} - run {currentRepetition}/{totalRepetitions}")
        @DisplayName("Should never exceed capacity under concurrent enrollment")
        void shouldNotOversellUnderConcurrency() throws InterruptedException {
            Course popular = new Course("CS300", "Popular Course", 3, "Dr. Smith", 30);
            AtomicInteger successes = new AtomicInteger();

            runConcurrently(50, n -> {
                if (popular.enroll(student(n))) {
                    successes.incrementAndGet();
                }
            });

            assertEquals(30, successes.get());
            assertEquals(30, popular.getEnrolledStudents());
            assertEquals(30, popular.getRoster().size());
        }

        @RepeatedTest(10)
        @DisplayName("Should respect waitlist limit under concurrent requests")
        void shouldRespectWaitlistLimitUnderConcurrency() throws InterruptedException {
            fillCourse();
            runConcurrently(20, n -> course.addToWaitlist(student(200 + n)));

            assertEquals(Course.MAX_WAITLIST_SIZE, course.getWaitlistSize());
        }

        @RepeatedTest(10)
        @DisplayName("Should restore empty state after enroll/drop cycle")
        void shouldRestoreStateAfterCycle() {
            fillCourse();
            for (int i = 1; i <= CAPACITY; i++) {
                assertTrue(course.drop(student(i)));
            }
            assertEquals(0, course.getEnrolledStudents());
            assertTrue(course.getRoster().isEmpty());
            assertEquals(CAPACITY, course.getAvailableSeats());
        }

        @RepeatedTest(10)
        @DisplayName("Should keep counts consistent after waitlist promotions")
        void shouldStayConsistentAfterPromotions() {
            fillCourse();
            course.addToWaitlist(student(4));
            course.addToWaitlist(student(5));

            course.drop(student(1));
            course.drop(student(2));

            assertAll(
                    () -> assertEquals(List.of(student(3), student(4), student(5)), course.getRoster()),
                    () -> assertEquals(0, course.getWaitlistSize()),
                    () -> assertEquals(course.getRoster().size(), course.getEnrolledStudents())
            );
        }

        @RepeatedTest(10)
        @DisplayName("Should keep seats plus enrolled equal to capacity")
        void shouldKeepSeatInvariant() {
            for (int i = 0; i < 5; i++) {
                course.enrollStudent();
                course.unenrollStudent();
                assertEquals(CAPACITY, course.getAvailableSeats() + course.getEnrolledStudents());
            }
        }
    }
}