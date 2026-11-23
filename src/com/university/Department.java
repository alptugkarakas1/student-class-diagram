package com.university;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * UML: Department "1" o-- "0..*" Student  (aggregation: students can exist without the department)
 */
public class Department {
    private final String code;
    private final String name;
    private final List<Student> students = new ArrayList<>();

    public Department(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() { return code; }
    public String getName() { return name; }

    public void addStudent(Student student) {
        if (!students.contains(student)) {
            students.add(student);
        }
    }

    public void removeStudent(Student student) {
        students.remove(student);
    }

    public List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }
}
