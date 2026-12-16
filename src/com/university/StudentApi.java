package com.university;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A simple REST API for the Student class implementation, using the HTTP methods
 * GET, POST, PUT and DELETE. Built only with the JDK's built-in HTTP server
 * (no external libraries). Data is kept in memory.
 *
 * Students
 *   GET    /students                                list all students
 *   GET    /students/{id}                           get one student (with enrollments and GPA)
 *   POST   /students                                create a student
 *   PUT    /students/{id}                           update e-mail and/or department
 *   DELETE /students/{id}                           delete a student
 * Enrollments
 *   POST   /students/{id}/enrollments               enroll in a course   {"courseCode","semester"}
 *   PUT    /students/{id}/enrollments/{code}        assign a grade       {"semester","grade"}
 *   DELETE /students/{id}/enrollments/{code}?semester=2026-Fall   drop a course
 * Read-only lists
 *   GET    /courses
 *   GET    /departments
 *
 * Run:
 *   javac -d out $(find src -name "*.java")
 *   java -cp out com.university.StudentApi        -> http://localhost:8080/students
 */
public class StudentApi {

    private static final Map<String, Student> students = new LinkedHashMap<>();
    private static final Map<String, Course> courses = new LinkedHashMap<>();
    private static final Map<String, Department> departments = new LinkedHashMap<>();

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        seedData();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/students", StudentApi::handleStudents);
        server.createContext("/courses", ex -> handleList(ex, coursesJson()));
        server.createContext("/departments", ex -> handleList(ex, departmentsJson()));
        server.start();
        System.out.println("Student API running on http://localhost:" + port);
    }

    /** Sample data, the same as in Main, so GET requests return something at the start. */
    static void seedData() {
        departments.put("SWE", new Department("SWE", "Software Engineering"));
        departments.put("CMPE", new Department("CMPE", "Computer Engineering"));
        courses.put("SWE202", new Course("SWE202", "Algorithms", 6, 40));
        courses.put("SWE301", new Course("SWE301", "Database Systems", 5, 40));
        courses.put("SWE304", new Course("SWE304", "Object-Oriented Design", 6, 40));
        courses.put("SWE499", new Course("SWE499", "Graduation Project", 8, 1));

        Student ali = new Student("2021001", "Ali", "Yilmaz", "ali.yilmaz@uni.edu.tr", 3,
                new Address("Kampus Cad. No:1", "Istanbul", "34000", "Turkiye"));
        ali.setDepartment(departments.get("SWE"));
        ali.enroll(courses.get("SWE202"), "2025-Fall").assignGrade(Grade.BA);
        ali.enroll(courses.get("SWE301"), "2026-Spring").assignGrade(Grade.AA);
        students.put(ali.getStudentId(), ali);
    }

    // =====================================================================  /students
    static void handleStudents(HttpExchange ex) throws IOException {
        try {
            String method = ex.getRequestMethod();
            String[] p = ex.getRequestURI().getPath().replaceAll("/+$", "").split("/");
            // p = ["", "students", id?, "enrollments"?, code?]

            if (p.length == 2) {                                              // /students
                if (method.equals("GET"))  { send(ex, 200, studentsJson()); return; }
                if (method.equals("POST")) { createStudent(ex); return; }
                notAllowed(ex); return;
            }

            Student s = students.get(p[2]);
            if (s == null) { sendError(ex, 404, "Student " + p[2] + " not found"); return; }

            if (p.length == 3) {                                              // /students/{id}
                switch (method) {
                    case "GET":    send(ex, 200, studentJson(s)); return;
                    case "PUT":    updateStudent(ex, s); return;
                    case "DELETE": deleteStudent(s); send(ex, 204, null); return;
                    default:       notAllowed(ex); return;
                }
            }

            if (p[3].equals("enrollments")) {
                if (p.length == 4) {                                          // /students/{id}/enrollments
                    if (method.equals("GET"))  { send(ex, 200, enrollmentsJson(s)); return; }
                    if (method.equals("POST")) { enroll(ex, s); return; }
                    notAllowed(ex); return;
                }
                if (p.length == 5) {                                          // /students/{id}/enrollments/{code}
                    Course c = courses.get(p[4]);
                    if (c == null) { sendError(ex, 404, "Course " + p[4] + " not found"); return; }
                    if (method.equals("PUT"))    { assignGrade(ex, s, c); return; }
                    if (method.equals("DELETE")) { drop(ex, s, c); return; }
                    notAllowed(ex); return;
                }
            }
            sendError(ex, 404, "Unknown path");
        } catch (IllegalArgumentException e) {      // invalid data, e.g. a bad e-mail (rule in Person.setEmail)
            sendError(ex, 400, e.getMessage());
        } catch (IllegalStateException e) {         // business rule broken, e.g. course full (rules in Student.enroll)
            sendError(ex, 409, e.getMessage());
        } catch (Exception e) {
            sendError(ex, 500, "Server error: " + e.getMessage());
        }
    }

    static void createStudent(HttpExchange ex) throws IOException {
        Map<String, String> b = parseJson(readBody(ex));
        String id = required(b, "studentId");
        if (students.containsKey(id)) { sendError(ex, 409, "Student " + id + " already exists"); return; }
        int year = Integer.parseInt(b.getOrDefault("year", "1"));
        if (year < 1 || year > 6) throw new IllegalArgumentException("Year must be between 1 and 6");
        Address address = new Address(b.getOrDefault("street", ""), b.getOrDefault("city", ""),
                b.getOrDefault("postalCode", ""), b.getOrDefault("country", ""));
        Student s = new Student(id, required(b, "firstName"), required(b, "lastName"),
                b.get("email"), year, address);                            // Person checks the e-mail
        if (b.containsKey("department")) s.setDepartment(department(b.get("department")));
        students.put(id, s);
        ex.getResponseHeaders().set("Location", "/students/" + id);
        send(ex, 201, studentJson(s));
    }

    static void updateStudent(HttpExchange ex, Student s) throws IOException {
        Map<String, String> b = parseJson(readBody(ex));
        if (!b.containsKey("email") && !b.containsKey("department"))
            throw new IllegalArgumentException("Nothing to update: send \"email\" and/or \"department\"");
        if (b.containsKey("email")) s.setEmail(b.get("email"));
        if (b.containsKey("department")) s.setDepartment(department(b.get("department")));
        send(ex, 200, studentJson(s));
    }

    static void deleteStudent(Student s) {
        for (Enrollment e : s.getEnrollments()) e.getCourse().decrementEnrollment();   // free the seats
        s.setDepartment(null);                                                         // leave the department
        students.remove(s.getStudentId());
    }

    static void enroll(HttpExchange ex, Student s) throws IOException {
        Map<String, String> b = parseJson(readBody(ex));
        Course c = courses.get(required(b, "courseCode"));
        if (c == null) { sendError(ex, 404, "Course " + b.get("courseCode") + " not found"); return; }
        s.enroll(c, required(b, "semester"));          // throws IllegalStateException -> 409
        send(ex, 201, studentJson(s));
    }

    static void assignGrade(HttpExchange ex, Student s, Course c) throws IOException {
        Map<String, String> b = parseJson(readBody(ex));
        String semester = required(b, "semester");
        Grade grade;
        try { grade = Grade.valueOf(required(b, "grade").toUpperCase()); }
        catch (IllegalArgumentException e) { throw new IllegalArgumentException("Grade must be one of AA, BA, BB, CB, CC, DC, DD, FF"); }
        for (Enrollment e : s.getEnrollments()) {
            if (e.getCourse() == c && e.getSemester().equals(semester)) {
                e.assignGrade(grade);
                send(ex, 200, studentJson(s));
                return;
            }
        }
        sendError(ex, 404, "Student is not enrolled in " + c.getCode() + " in " + semester);
    }

    static void drop(HttpExchange ex, Student s, Course c) throws IOException {
        String semester = queryParam(ex, "semester");
        if (semester == null) throw new IllegalArgumentException("Add ?semester=... to the URL");
        if (s.drop(c, semester)) send(ex, 200, studentJson(s));
        else sendError(ex, 409, "Cannot drop " + c.getCode() + ": not enrolled in " + semester + " or already graded");
    }

    static Department department(String code) {
        Department d = departments.get(code);
        if (d == null) throw new IllegalArgumentException("Unknown department: " + code);
        return d;
    }

    // =====================================================================  /courses, /departments
    static void handleList(HttpExchange ex, String json) throws IOException {
        if (ex.getRequestMethod().equals("GET")) send(ex, 200, json);
        else notAllowed(ex);
    }

    static String coursesJson() {
        StringBuilder sb = new StringBuilder("[");
        for (Course c : courses.values()) {
            if (sb.length() > 1) sb.append(",");
            sb.append("{\"code\":").append(q(c.getCode())).append(",\"title\":").append(q(c.getTitle()))
              .append(",\"credits\":").append(c.getCredits()).append(",\"capacity\":").append(c.getCapacity())
              .append(",\"hasSeat\":").append(c.hasSeat()).append("}");
        }
        return sb.append("]").toString();
    }

    static String departmentsJson() {
        StringBuilder sb = new StringBuilder("[");
        for (Department d : departments.values()) {
            if (sb.length() > 1) sb.append(",");
            sb.append("{\"code\":").append(q(d.getCode())).append(",\"name\":").append(q(d.getName()))
              .append(",\"students\":").append(d.getStudents().size()).append("}");
        }
        return sb.append("]").toString();
    }

    // =====================================================================  JSON helpers
    static String studentsJson() {
        StringBuilder sb = new StringBuilder("[");
        for (Student s : students.values()) {
            if (sb.length() > 1) sb.append(",");
            sb.append(studentJson(s));
        }
        return sb.append("]").toString();
    }

    static String studentJson(Student s) {
        return "{\"studentId\":" + q(s.getStudentId())
                + ",\"firstName\":" + q(s.getFirstName())
                + ",\"lastName\":" + q(s.getLastName())
                + ",\"email\":" + q(s.getEmail())
                + ",\"year\":" + s.getYear()
                + ",\"role\":" + q(s.getRole())
                + ",\"department\":" + (s.getDepartment() == null ? "null" : q(s.getDepartment().getCode()))
                + ",\"address\":" + q(s.getAddress().toString())
                + ",\"enrollments\":" + enrollmentsJson(s)
                + ",\"gpa\":" + String.format(java.util.Locale.US, "%.2f", s.calculateGPA())
                + ",\"completedCredits\":" + s.completedCredits() + "}";
    }

    static String enrollmentsJson(Student s) {
        StringBuilder sb = new StringBuilder("[");
        for (Enrollment e : s.getEnrollments()) {
            if (sb.length() > 1) sb.append(",");
            sb.append("{\"course\":").append(q(e.getCourse().getCode()))
              .append(",\"semester\":").append(q(e.getSemester()))
              .append(",\"grade\":").append(e.isGraded() ? q(e.getGrade().name()) : "null").append("}");
        }
        return sb.append("]").toString();
    }

    static String q(String v) {
        return "\"" + v.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    /** Reads a flat JSON object whose values are strings or whole numbers. */
    static Map<String, String> parseJson(String json) {
        if (json == null || !json.trim().startsWith("{"))
            throw new IllegalArgumentException("Request body must be a JSON object");
        Map<String, String> map = new LinkedHashMap<>();
        Matcher m = Pattern.compile("\"(\\w+)\"\\s*:\\s*(?:\"((?:[^\"\\\\]|\\\\.)*)\"|(-?\\d+))").matcher(json);
        while (m.find()) {
            String v = m.group(2) != null ? m.group(2).replace("\\\"", "\"").replace("\\\\", "\\") : m.group(3);
            map.put(m.group(1), v);
        }
        return map;
    }

    static String required(Map<String, String> b, String key) {
        String v = b.get(key);
        if (v == null || v.isBlank()) throw new IllegalArgumentException("\"" + key + "\" is required");
        return v;
    }

    static String queryParam(HttpExchange ex, String name) {
        String query = ex.getRequestURI().getRawQuery();
        if (query == null) return null;
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2 && kv[0].equals(name)) return URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
        }
        return null;
    }

    static String readBody(HttpExchange ex) throws IOException {
        return new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    static void notAllowed(HttpExchange ex) throws IOException {
        sendError(ex, 405, "Method " + ex.getRequestMethod() + " not allowed on " + ex.getRequestURI().getPath());
    }

    static void sendError(HttpExchange ex, int status, String message) throws IOException {
        send(ex, status, "{\"error\":" + q(message) + "}");
    }

    static void send(HttpExchange ex, int status, String json) throws IOException {
        if (json == null) { ex.sendResponseHeaders(status, -1); ex.close(); return; }   // 204 No Content
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }
}
