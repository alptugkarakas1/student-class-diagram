package com.university;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Simple Swing GUI for the Student class diagram.
 *
 * Tabs:
 *   Students       – list, add, update (e-mail / department) and delete students
 *   Enrollments    – enroll a student in a course, assign grades, drop courses, see GPA
 *   Courses        – list courses with seats left
 *
 * Every input is validated before it reaches the model classes, and the rules inside the
 * classes (Person.setEmail, Student.enroll, Student.drop) are also reported to the user.
 *
 * Run:
 *   javac -d out $(find src -name "*.java")
 *   java -cp out com.university.StudentGUI
 */
public class StudentGUI extends JFrame {

    // ---------------------------------------------------------------- model (in memory)
    final Map<String, Student> students = new LinkedHashMap<>();
    final Map<String, Course> courses = new LinkedHashMap<>();
    final Map<String, Department> departments = new LinkedHashMap<>();

    // ---------------------------------------------------------------- shared widgets
    private final JLabel status = new JLabel(" ");
    private static final Color OK = new Color(0x1B7A3A), ERR = new Color(0xB3261E);
    private static final Color FIELD_ERR = new Color(0xFDECEA);

    // Students tab
    final DefaultTableModel studentModel = readOnlyModel("Student ID", "Full name", "E-mail", "Year", "Department", "GPA", "Credits");
    final JTable studentTable = new JTable(studentModel);
    final JTextField idField = new JTextField(12), firstField = new JTextField(12), lastField = new JTextField(12),
            emailField = new JTextField(18), streetField = new JTextField(14), cityField = new JTextField(10),
            postalField = new JTextField(6), countryField = new JTextField(10);
    final JSpinner yearSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 6, 1));
    final JComboBox<String> deptBox = new JComboBox<>();
    final JButton addBtn = new JButton("Add student"), updateBtn = new JButton("Update"),
            deleteBtn = new JButton("Delete"), clearBtn = new JButton("Clear form");

    // Enrollments tab
    final JComboBox<String> enrStudentBox = new JComboBox<>();
    final DefaultTableModel enrModel = readOnlyModel("Course", "Title", "Credits", "Semester", "Grade");
    final JTable enrTable = new JTable(enrModel);
    final JComboBox<String> courseBox = new JComboBox<>();
    final JTextField semesterField = new JTextField("2026-Fall", 10);
    final JComboBox<String> gradeBox = new JComboBox<>();
    final JLabel summary = new JLabel(" ");

    // Courses tab
    final DefaultTableModel courseModel = readOnlyModel("Code", "Title", "Credits", "Capacity", "Enrolled", "Seats left", "Status");

    /** Set to false in automated tests so that the delete confirmation does not open a dialog. */
    boolean askBeforeDelete = true;

    public StudentGUI() {
        super("Student Management System");
        seedData();
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Students", studentsTab());
        tabs.addTab("Enrollments & Grades", enrollmentsTab());
        tabs.addTab("Courses", coursesTab());
        tabs.addChangeListener(e -> refreshAll());

        status.setBorder(new EmptyBorder(6, 10, 6, 10));
        JPanel root = new JPanel(new BorderLayout());
        root.add(header(), BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        root.add(status, BorderLayout.SOUTH);
        setContentPane(root);

        refreshAll();
        setSize(1180, 660);
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) { }
            new StudentGUI().setVisible(true);
        });
    }

    /** Sample data so that the tables are not empty at the start. */
    void seedData() {
        departments.put("SWE", new Department("SWE", "Software Engineering"));
        departments.put("CMPE", new Department("CMPE", "Computer Engineering"));
        departments.put("AI", new Department("AI", "Artificial Intelligence Engineering"));

        courses.put("SWE202", new Course("SWE202", "Algorithms", 6, 40));
        courses.put("SWE301", new Course("SWE301", "Database Systems", 5, 40));
        courses.put("SWE304", new Course("SWE304", "Object-Oriented Design", 6, 40));
        courses.put("AII003", new Course("AII003", "Principles of Software Engineering", 6, 30));
        courses.put("SWE499", new Course("SWE499", "Graduation Project", 8, 1));

        Student ali = new Student("2021001", "Ali", "Yilmaz", "ali.yilmaz@uni.edu.tr", 3,
                new Address("Kampus Cad. No:1", "Istanbul", "34000", "Turkiye"));
        ali.setDepartment(departments.get("SWE"));
        ali.enroll(courses.get("SWE202"), "2025-Fall").assignGrade(Grade.BA);
        ali.enroll(courses.get("SWE301"), "2026-Spring").assignGrade(Grade.AA);
        ali.enroll(courses.get("SWE304"), "2026-Fall");
        students.put(ali.getStudentId(), ali);

        Student ayse = new Student("2022014", "Ayse", "Demir", "ayse.demir@uni.edu.tr", 2,
                new Address("Ataturk Cad. 12", "Nicosia", "99010", "Cyprus"));
        ayse.setDepartment(departments.get("AI"));
        ayse.enroll(courses.get("AII003"), "2026-Fall");
        students.put(ayse.getStudentId(), ayse);
    }

    // ================================================================ layout
    private JComponent header() {
        JLabel title = new JLabel("Student Management System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        JLabel sub = new JLabel("GUI for the Student class diagram · Person, Student, Address, Department, Course, Enrollment, Grade");
        sub.setForeground(Color.DARK_GRAY);
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setBorder(new EmptyBorder(10, 12, 8, 12));
        p.add(title);
        p.add(sub);
        return p;
    }

    private JComponent studentsTab() {
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.setRowHeight(24);
        int[] widths = {70, 95, 165, 35, 150, 45, 70};
        for (int i = 0; i < widths.length; i++) studentTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillFormFromSelection();
        });

        for (String code : departments.keySet()) deptBox.addItem(code);
        deptBox.insertItemAt("(none)", 0);
        deptBox.setSelectedIndex(0);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new TitledBorder("Student details"));
        int r = 0;
        r = row(form, r, "Student ID *", idField, "7 digits, e.g. 2023005");
        r = row(form, r, "First name *", firstField, null);
        r = row(form, r, "Last name *", lastField, null);
        r = row(form, r, "E-mail *", emailField, "name@uni.edu.tr");
        r = row(form, r, "Year *", yearSpinner, "1 – 6");
        r = row(form, r, "Department", deptBox, null);
        r = row(form, r, "Street", streetField, null);
        r = row(form, r, "City", cityField, null);
        r = row(form, r, "Postal code", postalField, null);
        r = row(form, r, "Country", countryField, null);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 6, 6));
        buttons.add(addBtn); buttons.add(updateBtn); buttons.add(deleteBtn); buttons.add(clearBtn);
        GridBagConstraints c = gbc(0, r); c.gridwidth = 3; c.insets = new Insets(10, 4, 4, 4);
        form.add(buttons, c);
        c = gbc(0, r + 1); c.gridwidth = 3; c.weighty = 1;
        JLabel note = new JLabel("<html><div style='width:300px'><small>Fields with * are required. After a student is created, "
                + "only the e-mail and department can be changed (the other fields are final in the Student class).</small></div></html>");
        note.setForeground(Color.DARK_GRAY);
        form.add(note, c);

        addBtn.addActionListener(e -> addStudent());
        updateBtn.addActionListener(e -> updateStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        clearBtn.addActionListener(e -> clearForm());
        setEditing(false);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(studentTable), form);
        split.setResizeWeight(1.0);
        split.setDividerLocation(690);
        return split;
    }

    private JComponent enrollmentsTab() {
        enrTable.setRowHeight(24);
        enrTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        enrStudentBox.addActionListener(e -> refreshEnrollments());
        gradeBox.addItem("(select)");
        for (Grade g : Grade.values()) gradeBox.addItem(g.name());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Student:"));
        top.add(enrStudentBox);
        top.add(Box.createHorizontalStrut(20));
        summary.setFont(summary.getFont().deriveFont(Font.BOLD));
        top.add(summary);

        JPanel enrollPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        enrollPanel.setBorder(new TitledBorder("Enroll in a course"));
        JButton enrollBtn = new JButton("Enroll");
        enrollPanel.add(new JLabel("Course:")); enrollPanel.add(courseBox);
        enrollPanel.add(new JLabel("Semester:")); enrollPanel.add(semesterField);
        enrollPanel.add(enrollBtn);
        enrollPanel.add(hint("format: 2026-Fall / 2026-Spring / 2026-Summer"));

        JPanel gradePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        gradePanel.setBorder(new TitledBorder("Selected enrollment"));
        JButton gradeBtn = new JButton("Assign grade"), dropBtn = new JButton("Drop course");
        gradePanel.add(new JLabel("Grade:")); gradePanel.add(gradeBox); gradePanel.add(gradeBtn);
        gradePanel.add(Box.createHorizontalStrut(20)); gradePanel.add(dropBtn);
        gradePanel.add(hint("select a row in the table first"));

        enrollBtn.addActionListener(e -> enroll());
        gradeBtn.addActionListener(e -> assignGrade());
        dropBtn.addActionListener(e -> dropCourse());

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        bottom.add(enrollPanel);
        bottom.add(gradePanel);

        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBorder(new EmptyBorder(6, 6, 6, 6));
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(enrTable), BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private JComponent coursesTab() {
        JTable t = new JTable(courseModel);
        t.setRowHeight(24);
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(6, 6, 6, 6));
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        p.add(hint("Seats left = capacity − students enrolled. A full course cannot accept new enrollments."), BorderLayout.SOUTH);
        return p;
    }

    // ================================================================ Students actions
    void addStudent() {
        clearFieldErrors();
        String id = idField.getText().trim(), first = firstField.getText().trim(), last = lastField.getText().trim(),
                email = emailField.getText().trim();

        if (!id.matches("\\d{7}"))               { fieldError(idField, "Student ID must have exactly 7 digits."); return; }
        if (students.containsKey(id))            { fieldError(idField, "A student with ID " + id + " already exists."); return; }
        if (!isName(first))                      { fieldError(firstField, "First name is required and may contain only letters."); return; }
        if (!isName(last))                       { fieldError(lastField, "Last name is required and may contain only letters."); return; }
        if (!isEmail(email))                     { fieldError(emailField, "Enter a valid e-mail address, e.g. name@uni.edu.tr."); return; }
        if (!postalField.getText().trim().matches("\\d{0,10}")) { fieldError(postalField, "Postal code may contain only digits."); return; }

        try {
            Address address = new Address(streetField.getText().trim(), cityField.getText().trim(),
                    postalField.getText().trim(), countryField.getText().trim());
            Student s = new Student(id, first, last, email, (Integer) yearSpinner.getValue(), address);
            s.setDepartment(selectedDepartment());
            students.put(id, s);
            refreshAll();
            selectStudentRow(id);
            ok("Student " + s.getFullName() + " (" + id + ") was added.");
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    void updateStudent() {
        clearFieldErrors();
        Student s = selectedStudent();
        if (s == null) { error("Select a student in the table first."); return; }
        String email = emailField.getText().trim();
        if (!isEmail(email)) { fieldError(emailField, "Enter a valid e-mail address, e.g. name@uni.edu.tr."); return; }
        try {
            s.setEmail(email);
            s.setDepartment(selectedDepartment());
            refreshAll();
            selectStudentRow(s.getStudentId());
            ok("Student " + s.getStudentId() + " was updated.");
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    void deleteStudent() {
        Student s = selectedStudent();
        if (s == null) { error("Select a student in the table first."); return; }
        if (askBeforeDelete) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Delete " + s.getFullName() + " (" + s.getStudentId() + ")?\nAll of the student's enrollments will be removed.",
                    "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) return;
        }
        for (Enrollment e : s.getEnrollments()) e.getCourse().decrementEnrollment();   // free the seats
        s.setDepartment(null);
        students.remove(s.getStudentId());
        clearForm();
        refreshAll();
        ok("Student " + s.getStudentId() + " was deleted.");
    }

    void clearForm() {
        studentTable.clearSelection();
        for (JTextField f : new JTextField[]{idField, firstField, lastField, emailField, streetField, cityField, postalField, countryField})
            f.setText("");
        yearSpinner.setValue(1);
        deptBox.setSelectedIndex(0);
        clearFieldErrors();
        setEditing(false);
    }

    private void fillFormFromSelection() {
        Student s = selectedStudent();
        if (s == null) { setEditing(false); return; }
        clearFieldErrors();
        idField.setText(s.getStudentId());
        firstField.setText(s.getFirstName());
        lastField.setText(s.getLastName());
        emailField.setText(s.getEmail());
        yearSpinner.setValue(s.getYear());
        deptBox.setSelectedItem(s.getDepartment() == null ? "(none)" : s.getDepartment().getCode());
        Address a = s.getAddress();
        streetField.setText(a.getStreet()); cityField.setText(a.getCity());
        postalField.setText(a.getPostalCode()); countryField.setText(a.getCountry());
        setEditing(true);
    }

    /** In edit mode only e-mail and department can change; in add mode everything is editable. */
    private void setEditing(boolean editing) {
        for (JComponent f : new JComponent[]{idField, firstField, lastField, yearSpinner, streetField, cityField, postalField, countryField})
            f.setEnabled(!editing);
        addBtn.setEnabled(!editing);
        updateBtn.setEnabled(editing);
        deleteBtn.setEnabled(editing);
    }

    // ================================================================ Enrollment actions
    void enroll() {
        Student s = enrollmentStudent();
        if (s == null) { error("Choose a student first."); return; }
        Course c = courses.get(code(courseBox));
        String semester = semesterField.getText().trim();
        semesterField.setBackground(Color.WHITE);
        if (c == null) { error("Choose a course."); return; }
        if (!semester.matches("\\d{4}-(Fall|Spring|Summer)")) {
            semesterField.setBackground(FIELD_ERR);
            error("Semester must look like 2026-Fall, 2026-Spring or 2026-Summer.");
            return;
        }
        try {
            s.enroll(c, semester);                     // rules: not twice, course not full, credit limit
            refreshAll();
            ok(s.getFullName() + " was enrolled in " + c.getCode() + " for " + semester + ".");
        } catch (IllegalStateException ex) {
            error("Cannot enroll: " + ex.getMessage());
        }
    }

    void assignGrade() {
        Enrollment e = selectedEnrollment();
        if (e == null) { error("Select an enrollment in the table first."); return; }
        if (gradeBox.getSelectedIndex() <= 0) { error("Choose a grade (AA – FF)."); return; }
        Grade g = Grade.valueOf((String) gradeBox.getSelectedItem());
        e.assignGrade(g);
        refreshAll();
        ok("Grade " + g + " was assigned for " + e.getCourse().getCode() + " (" + e.getSemester() + ").");
    }

    void dropCourse() {
        Enrollment e = selectedEnrollment();
        if (e == null) { error("Select an enrollment in the table first."); return; }
        Student s = e.getStudent();
        if (s.drop(e.getCourse(), e.getSemester())) {
            refreshAll();
            ok(e.getCourse().getCode() + " was dropped.");
        } else {
            error("A graded course cannot be dropped.");
        }
    }

    // ================================================================ refresh
    void refreshAll() {
        String selectedId = selectedStudent() == null ? null : selectedStudent().getStudentId();

        studentModel.setRowCount(0);
        for (Student s : students.values())
            studentModel.addRow(new Object[]{s.getStudentId(), s.getFullName(), s.getEmail(), s.getYear(),
                    s.getDepartment() == null ? "-" : s.getDepartment().getName(),
                    String.format("%.2f", s.calculateGPA()), s.completedCredits()});
        if (selectedId != null) selectStudentRow(selectedId);

        String chosen = (String) enrStudentBox.getSelectedItem();
        enrStudentBox.removeAllItems();
        for (Student s : students.values()) enrStudentBox.addItem(s.getStudentId() + " – " + s.getFullName());
        if (chosen != null) enrStudentBox.setSelectedItem(chosen);

        String chosenCourse = (String) courseBox.getSelectedItem();
        courseBox.removeAllItems();
        for (Course c : courses.values()) courseBox.addItem(c.getCode() + " – " + c.getTitle());
        if (chosenCourse != null) courseBox.setSelectedItem(chosenCourse);

        courseModel.setRowCount(0);
        for (Course c : courses.values()) {
            int enrolled = enrolledCount(c);
            courseModel.addRow(new Object[]{c.getCode(), c.getTitle(), c.getCredits(), c.getCapacity(), enrolled,
                    c.getCapacity() - enrolled, c.hasSeat() ? "Open" : "Full"});
        }
        refreshEnrollments();
    }

    void refreshEnrollments() {
        int keep = enrTable.getSelectedRow();
        enrModel.setRowCount(0);
        Student s = enrollmentStudent();
        if (s == null) { summary.setText(" "); return; }
        for (Enrollment e : s.getEnrollments())
            enrModel.addRow(new Object[]{e.getCourse().getCode(), e.getCourse().getTitle(), e.getCourse().getCredits(),
                    e.getSemester(), e.isGraded() ? e.getGrade().name() : "in progress"});
        if (keep >= 0 && keep < enrModel.getRowCount()) enrTable.setRowSelectionInterval(keep, keep);
        summary.setText(String.format("GPA: %.2f   ·   Completed credits: %d   ·   Credits in %s: %d / %d",
                s.calculateGPA(), s.completedCredits(), semesterField.getText().trim(),
                s.creditsInSemester(semesterField.getText().trim()), Student.MAX_CREDITS_PER_SEMESTER));
    }

    // ================================================================ helpers
    Student selectedStudent() {
        int row = studentTable.getSelectedRow();
        return row < 0 ? null : students.get((String) studentModel.getValueAt(row, 0));
    }

    Student enrollmentStudent() {
        return students.get(code(enrStudentBox));
    }

    Enrollment selectedEnrollment() {
        Student s = enrollmentStudent();
        int row = enrTable.getSelectedRow();
        return (s == null || row < 0 || row >= s.getEnrollments().size()) ? null : s.getEnrollments().get(row);
    }

    void selectStudentRow(String id) {
        for (int i = 0; i < studentModel.getRowCount(); i++)
            if (studentModel.getValueAt(i, 0).equals(id)) { studentTable.setRowSelectionInterval(i, i); return; }
    }

    private Department selectedDepartment() {
        Object v = deptBox.getSelectedItem();
        return v == null || v.equals("(none)") ? null : departments.get((String) v);
    }

    int enrolledCount(Course c) {
        int n = 0;
        for (Student s : students.values())
            for (Enrollment e : s.getEnrollments()) if (e.getCourse() == c) n++;
        return n;
    }

    private static String code(JComboBox<String> box) {
        Object v = box.getSelectedItem();
        return v == null ? null : ((String) v).split(" – ")[0];
    }

    static boolean isName(String s) { return s.matches("[\\p{L}][\\p{L} '-]{0,39}"); }
    static boolean isEmail(String s) { return s.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"); }

    private void fieldError(JComponent field, String message) {
        field.setBackground(FIELD_ERR);
        field.requestFocusInWindow();
        error(message);
    }

    private void clearFieldErrors() {
        for (JTextField f : new JTextField[]{idField, firstField, lastField, emailField, postalField}) f.setBackground(Color.WHITE);
    }

    private void ok(String msg)    { status.setForeground(OK);  status.setText("✔ " + msg); }
    private void error(String msg) { status.setForeground(ERR); status.setText("✖ " + msg); }
    String statusText() { return status.getText(); }

    private static int row(JPanel form, int r, String label, JComponent field, String hint) {
        form.add(new JLabel(label), gbc(0, r));
        GridBagConstraints c = gbc(1, r); c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        form.add(field, c);
        if (hint != null) form.add(hint(hint), gbc(2, r));
        return r + 1;
    }

    private static GridBagConstraints gbc(int x, int y) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x; c.gridy = y; c.anchor = GridBagConstraints.WEST; c.insets = new Insets(3, 4, 3, 4);
        return c;
    }

    private static JLabel hint(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Color.GRAY);
        l.setFont(l.getFont().deriveFont(11f));
        return l;
    }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }
}
