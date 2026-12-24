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

## Student API (HTTP methods)

`StudentApi.java` turns the Student class implementation into a simple **REST API**.
It uses the HTTP methods **GET, POST, PUT and DELETE** (CRUD) and is built only with the
JDK's built-in HTTP server (`com.sun.net.httpserver`), so it needs **no external libraries**.
Data is kept in memory and starts with the same sample student as `Main`.

### Run

```bash
javac -d out $(find src -name "*.java")
java -cp out com.university.StudentApi      # http://localhost:8080/students
```

In a second terminal, `./test_api.sh` calls every endpoint; its output is in `test_output.txt`.

### Endpoints

| Method | Path | Description | Success |
|---|---|---|---|
| GET | `/students` | List all students | 200 OK |
| GET | `/students/{id}` | Get one student with enrollments, GPA and completed credits | 200 OK |
| POST | `/students` | Create a student | 201 Created |
| PUT | `/students/{id}` | Update e-mail and/or department | 200 OK |
| DELETE | `/students/{id}` | Delete a student | 204 No Content |
| GET | `/students/{id}/enrollments` | List a student's enrollments | 200 OK |
| POST | `/students/{id}/enrollments` | Enroll in a course | 201 Created |
| PUT | `/students/{id}/enrollments/{code}` | Assign a grade | 200 OK |
| DELETE | `/students/{id}/enrollments/{code}?semester=...` | Drop a course | 200 OK |
| GET | `/courses` | List courses | 200 OK |
| GET | `/departments` | List departments | 200 OK |

### Error responses

| Status | When |
|---|---|
| 400 Bad Request | Invalid data, e.g. an invalid e-mail or a missing required field |
| 404 Not Found | Student or course does not exist |
| 405 Method Not Allowed | The HTTP method is not supported on that path |
| 409 Conflict | Student already exists, already enrolled, course is full, or credit limit exceeded |

Errors are returned as JSON, e.g. `{"error":"SWE499 is full"}`.
The business rules come from the classes themselves (`Person.setEmail`, `Student.enroll`, `Student.drop`).

### Examples

```bash
# create a student
curl -X POST http://localhost:8080/students -H "Content-Type: application/json" \
     -d '{"studentId":"2021002","firstName":"Ayse","lastName":"Demir","email":"ayse.demir@uni.edu.tr","year":2,"department":"SWE"}'

# enroll in a course
curl -X POST http://localhost:8080/students/2021002/enrollments -H "Content-Type: application/json" \
     -d '{"courseCode":"SWE304","semester":"2026-Fall"}'

# assign a grade
curl -X PUT http://localhost:8080/students/2021002/enrollments/SWE304 -H "Content-Type: application/json" \
     -d '{"semester":"2026-Fall","grade":"BB"}'

# delete the student
curl -X DELETE http://localhost:8080/students/2021002
```

## Graphical User Interface (GUI)

`StudentGUI.java` is a simple desktop GUI for the Student class diagram, built with **Java Swing**
(part of the JDK, no external libraries). It works directly with the model classes
`Person`, `Student`, `Address`, `Department`, `Course`, `Enrollment` and `Grade`.

### Run

```bash
javac -d out $(find src -name "*.java")
java -cp out com.university.StudentGUI
```

### Features

| Tab | What the user can do | Classes used |
|---|---|---|
| **Students** | List students; add a new student (ID, name, e-mail, year, department, address); update e-mail and department; delete a student (with confirmation) | `Student`, `Person`, `Address`, `Department` |
| **Enrollments & Grades** | Choose a student; enroll in a course for a semester; assign a grade (AA–FF); drop a course; see GPA, completed credits and credits per semester | `Enrollment`, `Course`, `Grade` |
| **Courses** | See every course with capacity, enrolled students, seats left and Open/Full status | `Course` |

### Input validation

Every input is checked before it reaches the model, and the wrong field is highlighted in red.
Messages appear in the status bar at the bottom (green = success, red = error).

| Input | Rule |
|---|---|
| Student ID | exactly 7 digits and not already used |
| First / last name | required, letters only |
| E-mail | valid format, e.g. `name@uni.edu.tr` |
| Year | 1 – 6 (spinner) |
| Postal code | digits only |
| Semester | `2026-Fall`, `2026-Spring` or `2026-Summer` |
| Grade | must be chosen from AA, BA, BB, CB, CC, DC, DD, FF |

The business rules inside the classes are shown to the user as well: a student cannot enroll
in the same course twice, a full course cannot accept new students, the credit limit per semester
(`MAX_CREDITS_PER_SEMESTER = 30`) cannot be exceeded, and a graded course cannot be dropped.
Fields that are `final` in the `Student` class (ID, names, year, address) are read-only after a student is created.

### Screenshots

**Students** – list and form

![Students tab](docs/gui-students.png)

**Input validation** – invalid student ID

![Validation error](docs/gui-validation.png)

**Enrollments & Grades** – GPA and credits update automatically

![Enrollments tab](docs/gui-enrollments.png)

**Courses** – seats left and status

![Courses tab](docs/gui-courses.png)
