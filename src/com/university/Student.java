package com.university;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Central class of the diagram.
 *
 * UML:
 *   Student --|> Person                      (inheritance)
 *   Student *-- "1" Address                  (composition)
 *   Student "0..*" --o "1" Department        (aggregation)
 *   Student "1" -- "0..*" Enrollment          (association)
 */
public class Student extends Person {
    public static final int MAX_CREDITS_PER_SEMESTER = 30;

    private final String studentId;
    private int year;
    private final Address address;
    private Department department;
    private final List<Enrollment> enrollments = new ArrayList<>();

    public Student(String studentId, String firstName, String lastName, String email,
                   int year, Address address) {
        super(firstName, lastName, email);
        this.studentId = studentId;
        this.year = year;
        this.address = address;
    }

    // ---- getters / setters -------------------------------------------------
    public String getStudentId()       { return studentId; }
    public int getYear()               { return year; }
    public Address getAddress()        { return address; }
    public Department getDepartment()  { return department; }

    public void promote() { year++; }

    public void setDepartment(Department newDepartment) {
        if (department != null) department.removeStudent(this);
        department = newDepartment;
        if (newDepartment != null) newDepartment.addStudent(this);
    }

    public List<Enrollment> getEnrollments() {
        return Collections.unmodifiableList(enrollments);
    }

    // ---- behaviour ---------------------------------------------------------
    public Enrollment enroll(Course course, String semester) {
        if (findEnrollment(course, semester).isPresent()) {
            throw new IllegalStateException(getFullName() + " is already enrolled in " + course.getCode());
        }
        if (!course.hasSeat()) {
            throw new IllegalStateException(course.getCode() + " is full");
        }
        if (creditsInSemester(semester) + course.getCredits() > MAX_CREDITS_PER_SEMESTER) {
            throw new IllegalStateException("Credit limit exceeded for " + semester);
        }
        Enrollment e = new Enrollment(this, course, semester);
        enrollments.add(e);
        course.incrementEnrollment();
        return e;
    }

    public boolean drop(Course course, String semester) {
        Optional<Enrollment> e = findEnrollment(course, semester);
        if (e.isPresent() && !e.get().isGraded()) {
            enrollments.remove(e.get());
            course.decrementEnrollment();
            return true;
        }
        return false;
    }

    public int creditsInSemester(String semester) {
        return enrollments.stream()
                .filter(e -> e.getSemester().equals(semester))
                .mapToInt(e -> e.getCourse().getCredits())
                .sum();
    }

    /** Credit-weighted GPA over all graded courses (4.0 scale). */
    public double calculateGPA() {
        double points = 0;
        int credits = 0;
        for (Enrollment e : enrollments) {
            if (e.isGraded()) {
                int c = e.getCourse().getCredits();
                points += e.getGrade().getPoints() * c;
                credits += c;
            }
        }
        return credits == 0 ? 0.0 : points / credits;
    }

    public int completedCredits() {
        return enrollments.stream()
                .filter(e -> e.isGraded() && e.getGrade().isPassing())
                .mapToInt(e -> e.getCourse().getCredits())
                .sum();
    }

    private Optional<Enrollment> findEnrollment(Course course, String semester) {
        return enrollments.stream()
                .filter(e -> e.getCourse().equals(course) && e.getSemester().equals(semester))
                .findFirst();
    }

    @Override
    public String getRole() { return "Student"; }

    @Override
    public String toString() {
        return String.format("%s (%s), year %d, %s", getFullName(), studentId, year,
                department == null ? "no department" : department.getName());
    }
}
