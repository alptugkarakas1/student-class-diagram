package com.university;

/**
 * Abstract base class for every person in the university system.
 * UML: <<abstract>> Person  (Student --|> Person)
 */
public abstract class Person {
    private final String firstName;
    private final String lastName;
    private String email;

    protected Person(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        setEmail(email);
    }

    public String getFirstName() { return firstName; }
    public String getLastName()  { return lastName; }
    public String getEmail()     { return email; }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid e-mail: " + email);
        }
        this.email = email;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    /** Each subclass describes its role in the system. */
    public abstract String getRole();
}
