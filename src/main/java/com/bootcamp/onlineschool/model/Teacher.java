package com.bootcamp.onlineschool.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A teacher who belongs to a department and teaches courses.
 * Two teachers are equal when they have the same id.
 */
public class Teacher {
    /** Minimum years of experience for a teacher to count as experienced. */
    public static final int EXPERIENCED_YEARS = 5;

    private final String id;
    private String name;
    private String email;
    private String department;
    private int yearsOfExperience;
    private final List<Course> courses = new ArrayList<>();

    /**
     * Creates a teacher.
     */
    public Teacher(String id, String name, String email, String department, int yearsOfExperience) {
        this.id = requireNotBlank(id, "Id");
        this.name = requireNotBlank(name, "Name");
        this.email = validateEmail(email);
        this.department = department;
        this.yearsOfExperience = validateYears(yearsOfExperience);
    }

    private static String requireNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }

    private static String validateEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email must contain @");
        }
        return email;
    }

    private static int validateYears(int years) {
        if (years < 0) {
            throw new IllegalArgumentException("Years of experience must not be negative");
        }
        return years;
    }

    /**
     * Adds a course to this teacher.
     */
    public boolean addCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        if (courses.contains(course)) {
            return false;
        }
        return courses.add(course);
    }

    /**
     * Removes a course from this teacher.
     */
    public boolean removeCourse(Course course) {
        return courses.remove(course);
    }

    public int getCourseCount() {
        return courses.size();
    }

    public boolean isExperienced() {
        return yearsOfExperience >= EXPERIENCED_YEARS;
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireNotBlank(name, "Name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = validateEmail(email);
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(int yearsOfExperience) {
        this.yearsOfExperience = validateYears(yearsOfExperience);
    }

    @Override
    public String toString() {
        return String.format("Teacher{id='%s', name='%s', department='%s', years=%d, courses=%d}",
                id, name, department, yearsOfExperience, courses.size());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Teacher teacher = (Teacher) o;
        return Objects.equals(id, teacher.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}