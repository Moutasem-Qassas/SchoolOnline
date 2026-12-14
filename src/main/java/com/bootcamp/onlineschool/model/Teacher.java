package com.bootcamp.onlineschool.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A teacher who belongs to a department and teaches courses.
 */
public class Teacher extends User {
    private String department;
    private final List<Course> coursesTaught = new ArrayList<>();

    /**
     * Creates a teacher.
     */
    public Teacher(String id, String name, String email, String department) {
        super(id, name, email);
        this.department = department;
    }

    @Override
    public String getRole() {
        return "Teacher";
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    /**
     * Assigns a course to this teacher.
     */
    public boolean assignCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        if (coursesTaught.contains(course)) {
            return false;
        }
        return coursesTaught.add(course);
    }

    /**
     * Removes a course from this teacher by its ID.
     */
    public boolean removeCourse(String courseId) {
        return coursesTaught.removeIf(c -> c.getCourseId().equals(courseId));
    }

    public List<Course> getCoursesTaught() {
        return Collections.unmodifiableList(coursesTaught);
    }
}