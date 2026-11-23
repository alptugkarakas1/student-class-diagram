package com.university;

/**
 * UML association class between Student and Course.
 * Holds the semester and (once assigned) the grade.
 */
public class Enrollment {
    private final Student student;
    private final Course course;
    private final String semester;
    private Grade grade; // null until graded

    Enrollment(Student student, Course course, String semester) {
        this.student = student;
        this.course = course;
        this.semester = semester;
    }

    public Student getStudent() { return student; }
    public Course getCourse()   { return course; }
    public String getSemester() { return semester; }
    public Grade getGrade()     { return grade; }

    public void assignGrade(Grade grade) { this.grade = grade; }

    public boolean isGraded() { return grade != null; }

    @Override
    public String toString() {
        return course.getCode() + " [" + semester + "] " + (isGraded() ? grade : "in progress");
    }
}
