package com.university;

/**
 * UML: Course — referenced by Enrollment (Student "1" -- "0..*" Enrollment "0..*" -- "1" Course)
 */
public class Course {
    private final String code;
    private final String title;
    private final int credits;
    private final int capacity;
    private int enrolledCount;

    public Course(String code, String title, int credits, int capacity) {
        if (credits <= 0) throw new IllegalArgumentException("Credits must be positive");
        this.code = code;
        this.title = title;
        this.credits = credits;
        this.capacity = capacity;
    }

    public String getCode()    { return code; }
    public String getTitle()   { return title; }
    public int getCredits()    { return credits; }
    public int getCapacity()   { return capacity; }

    public boolean hasSeat() {
        return enrolledCount < capacity;
    }

    void incrementEnrollment() { enrolledCount++; }
    void decrementEnrollment() { if (enrolledCount > 0) enrolledCount--; }

    @Override
    public String toString() {
        return code + " - " + title + " (" + credits + " cr)";
    }
}
