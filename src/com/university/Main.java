package com.university;

/** Small demo that exercises every relationship in the class diagram. */
public class Main {
    public static void main(String[] args) {
        Department swe = new Department("SWE", "Software Engineering");

        Address address = new Address("Kampus Cad. No:1", "Istanbul", "34000", "Turkiye");
        Student ali = new Student("2021001", "Ali", "Yilmaz", "ali.yilmaz@uni.edu.tr", 3, address);
        ali.setDepartment(swe);

        Course oop   = new Course("SWE304", "Object-Oriented Design", 6, 40);
        Course db    = new Course("SWE301", "Database Systems", 5, 40);
        Course algo  = new Course("SWE202", "Algorithms", 6, 40);

        ali.enroll(algo, "2025-Fall").assignGrade(Grade.BA);
        ali.enroll(db,   "2026-Spring").assignGrade(Grade.AA);
        ali.enroll(oop,  "2026-Fall");

        System.out.println(ali);
        System.out.println("Role: " + ali.getRole());
        System.out.println("Address: " + ali.getAddress());
        System.out.println("Enrollments:");
        ali.getEnrollments().forEach(e -> System.out.println("  " + e));
        System.out.printf("GPA: %.2f%n", ali.calculateGPA());
        System.out.println("Completed credits: " + ali.completedCredits());
        System.out.println("Students in " + swe.getName() + ": " + swe.getStudents().size());
    }
}
