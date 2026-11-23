# Student Class Diagram → Java Code

This repository maps a UML class diagram centred on a **Student** class to Java code.

## Class Diagram

```mermaid
classDiagram
    direction LR

    class Person {
        <<abstract>>
        -String firstName
        -String lastName
        -String email
        +getFullName() String
        +setEmail(String email) void
        +getRole()* String
    }

    class Student {
        +int MAX_CREDITS_PER_SEMESTER$
        -String studentId
        -int year
        +enroll(Course c, String semester) Enrollment
        +drop(Course c, String semester) boolean
        +calculateGPA() double
        +completedCredits() int
        +creditsInSemester(String semester) int
        +promote() void
        +setDepartment(Department d) void
        +getRole() String
    }

    class Address {
        -String street
        -String city
        -String postalCode
        -String country
    }

    class Department {
        -String code
        -String name
        +addStudent(Student s) void
        +removeStudent(Student s) void
        +getStudents() List~Student~
    }

    class Course {
        -String code
        -String title
        -int credits
        -int capacity
        -int enrolledCount
        +hasSeat() boolean
    }

    class Enrollment {
        -String semester
        -Grade grade
        +assignGrade(Grade g) void
        +isGraded() boolean
    }

    class Grade {
        <<enumeration>>
        AA
        BA
        BB
        CB
        CC
        DC
        DD
        FF
        +getPoints() double
        +isPassing() boolean
    }

    Person <|-- Student : inheritance
    Student *-- "1" Address : composition
    Department "1" o-- "0..*" Student : aggregation
    Student "1" -- "0..*" Enrollment : enrolls
    Enrollment "0..*" --> "1" Course : for
    Enrollment --> Grade : uses
```

## How the diagram maps to code

| UML element | Java construct | File |
|---|---|---|
| Abstract class `Person`, abstract method `getRole()` | `abstract class`, `abstract` method | `Person.java` |
| Generalization (Student is a Person) | `class Student extends Person` | `Student.java` |
| Composition `Student *-- Address` | `final Address` field set in the constructor | `Student.java` |
| Aggregation `Department o-- Student` | `List<Student>` in `Department`, bidirectional link kept by `setDepartment()` | `Department.java`, `Student.java` |
| Association class `Enrollment` (Student ↔ Course) | Class holding `Student`, `Course`, `semester`, `grade` | `Enrollment.java` |
| Multiplicity `0..*` | `List<Enrollment>` | `Student.java` |
| Enumeration `Grade` | Java `enum` with points | `Grade.java` |
| Visibility `-` / `+` | `private` / `public` | all |
| Static attribute (underlined) | `public static final` | `Student.java` |

## Run

```bash
javac -d out $(find src -name "*.java")
java -cp out com.university.Main
```

Expected output:

```
Ali Yilmaz (2021001), year 3, Software Engineering
Role: Student
Address: Kampus Cad. No:1, 34000 Istanbul, Turkiye
Enrollments:
  SWE202 [2025-Fall] BA
  SWE301 [2026-Spring] AA
  SWE304 [2026-Fall] in progress
GPA: 3.73
Completed credits: 11
Students in Software Engineering: 1
```
