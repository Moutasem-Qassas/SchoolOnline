package com.bootcamp.onlineschool.comparator;

import com.bootcamp.onlineschool.model.Student;

import java.util.Comparator;
import java.util.Locale;

/**
 * Sorts students by email domain (case-insensitive), then by name.
 * Students with a null or malformed email sort last.
 */
public class StudentEmailDomainComparator implements Comparator<Student> {

    private static final Comparator<Student> DELEGATE = Comparator
            .comparing(StudentEmailDomainComparator::domainOf,
                    Comparator.nullsLast(Comparator.<String>naturalOrder()))
            .thenComparing(new StudentNameComparator());

    @Override
    public int compare(Student a, Student b) {
        return DELEGATE.compare(a, b);
    }

    private static String domainOf(Student s) {
        String email = s.getEmail();
        if (email == null || !email.contains("@")) {
            return null;
        }
        return email.substring(email.indexOf('@') + 1).toLowerCase(Locale.ROOT);
    }
}