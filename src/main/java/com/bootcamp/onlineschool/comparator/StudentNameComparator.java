package com.bootcamp.onlineschool.comparator;

import com.bootcamp.onlineschool.model.Student;

import java.util.Comparator;

/**
 * Sorts students by name, ignoring case. Students with a null name sort last.
 */
public class StudentNameComparator implements Comparator<Student> {

    private static final Comparator<Student> DELEGATE = Comparator.comparing(
            Student::getName,
            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));

    @Override
    public int compare(Student a, Student b) {
        return DELEGATE.compare(a, b);
    }
}