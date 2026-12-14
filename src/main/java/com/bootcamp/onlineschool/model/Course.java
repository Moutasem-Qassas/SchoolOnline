package com.bootcamp.onlineschool.model;

import java.util.Objects;
import java.util.ArrayList;
import java.util.List;

/**
 * Course class demonstrating:
 * - Encapsulation
 * - Validation
 * - Object equality
 */
public class Course {
    private String courseId;
    private String courseName;
    private int credits;
    private String instructor;
    private int maxStudents;
    private int enrolledStudents;
    public static final int DEFAULT_MAX_CAPACITY = 30;
    public static final int MAX_WAITLIST_SIZE = 10;

    private final List<Student> roster = new ArrayList<>();
    private final List<Student> waitlist = new ArrayList<>();
    
    public Course(String courseId, String courseName, int credits, String instructor, int maxStudents) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.credits = credits;
        this.instructor = instructor;
        this.maxStudents = maxStudents;
        this.enrolledStudents = 0;
    }

    /**
     * Creates a course with the default capacity of {@value #DEFAULT_MAX_CAPACITY} students.
     */
    public Course(String courseId, String courseName, int credits, String instructor) {
        this(courseId, courseName, credits, instructor, DEFAULT_MAX_CAPACITY);
    }
    
    public String getCourseId() {
        return courseId;
    }
    
    public String getCourseName() {
        return courseName;
    }
    
    public int getCredits() {
        return credits;
    }
    
    public String getInstructor() {
        return instructor;
    }
    
    public int getMaxStudents() {
        return maxStudents;
    }
    
    public synchronized int getEnrolledStudents() {
        return enrolledStudents;
    }
    
    public synchronized int getAvailableSeats() {
        return maxStudents - enrolledStudents;
    }
    
    public synchronized boolean isFull() {
        return enrolledStudents >= maxStudents;
    }
    
    public synchronized boolean enrollStudent() {
        if (isFull()) {
            return false;
        }
        enrolledStudents++;
        return true;
    }
    
    public synchronized boolean unenrollStudent() {
        if (enrolledStudents <= 0) {
            return false;
        }
        enrolledStudents--;
        return true;
    }
    
    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }

    /**
     * Enrolls a named student if a seat is available.
     *
     * @param student the student to enroll
     * @return true if enrolled; false if the course is full or the student is already enrolled or waitlisted
     * @throws IllegalArgumentException if student is null
     */
    public synchronized boolean enroll(Student student) {
        requireStudent(student);
        if (roster.contains(student) || waitlist.contains(student) || isFull()) {
            return false;
        }
        roster.add(student);
        enrolledStudents++;
        return true;
    }

    /**
     * Adds a student to the end of the waitlist. Only allowed when the course is full.
     *
     * @param student the student to waitlist
     * @return true if added; false if the course has free seats, the student is already
     *         enrolled or waitlisted, or the waitlist is full
     * @throws IllegalArgumentException if student is null
     */
    public synchronized boolean addToWaitlist(Student student) {
        requireStudent(student);
        if (!isFull()
                || roster.contains(student)
                || waitlist.contains(student)
                || waitlist.size() >= MAX_WAITLIST_SIZE) {
            return false;
        }
        return waitlist.add(student);
    }

    /**
     * Drops a student from the course or from the waitlist.
     * When an enrolled student drops, the first waitlisted student is enrolled in their place (FIFO).
     */
    public synchronized boolean drop(Student student) {
        if (roster.remove(student)) {
            enrolledStudents--;
            if (!waitlist.isEmpty()) {
                roster.add(waitlist.remove(0));
                enrolledStudents++;
            }
            return true;
        }
        return waitlist.remove(student);
    }

    public synchronized List<Student> getRoster() {
        return List.copyOf(roster);
    }

    public synchronized List<Student> getWaitlist() {
        return List.copyOf(waitlist);
    }

    public synchronized int getWaitlistSize() {
        return waitlist.size();
    }

    private static void requireStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
    }

    @Override
    public String toString() {
        return String.format("Course{id='%s', name='%s', credits=%d, instructor='%s', enrolled=%d/%d}",
                courseId, courseName, credits, instructor, enrolledStudents, maxStudents);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Course course = (Course) o;
        return Objects.equals(courseId, course.courseId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(courseId);
    }
}
