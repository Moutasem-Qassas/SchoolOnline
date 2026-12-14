package com.bootcamp.onlineschool.comparator;

import com.bootcamp.onlineschool.model.Student;

import java.util.Comparator;

/**
 * Sorts students by GPA descending, then by name ascending (case-insensitive) to break ties.
 */
public class StudentGpaNameComparator implements Comparator<Student> {

    private static final Comparator<Student> DELEGATE = Comparator
            .comparingDouble(Student::getGpa).reversed()
            .thenComparing(new StudentNameComparator());

    @Override
    public int compare(Student a, Student b) {
        return DELEGATE.compare(a, b);
    }
}