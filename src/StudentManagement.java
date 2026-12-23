
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.sql.*;

public class StudentManagement extends JFrame {

    private final Color navy = new Color(13, 15, 29);
    private final Color panel = new Color(31, 34, 55);
    private final Color textColor = new Color(242, 244, 255);
    private final Color muted = new Color(164, 171, 198);
    private final Color borderColor = new Color(57, 62, 88);
    private final Color purple = new Color(105, 76, 220);
    private final Color background = new Color(17, 19, 35);

    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public StudentManagement() {
        setTitle("EduTrack | Student Management");
        setSize(1350, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        getContentPane().setBackground(background);

        UIManager.put("OptionPane.background", panel);
        UIManager.put("Panel.background", panel);
        UIManager.put("OptionPane.messageForeground", textColor);
        UIManager.put("Button.background", purple);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("TextField.background", new Color(39, 43, 67));
        UIManager.put("TextField.foreground", textColor);
        UIManager.put("ComboBox.background", new Color(39, 43, 67));
        UIManager.put("ComboBox.foreground", textColor);

        add(createHeader(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        loadStudents("");
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(navy);
        header.setBorder(new EmptyBorder(22, 30, 22, 30));

        JLabel title = new JLabel("Student Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
            "Manage student information and records"
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(new Color(205, 210, 235));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(title);
        text.add(Box.createVerticalStrut(5));
        text.add(subtitle);

        header.add(text, BorderLayout.WEST);
        return header;
    }

    private JPanel createMainPanel() {
        JPanel main = new JPanel(new BorderLayout(15, 20));
        main.setBackground(background);
        main.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setOpaque(false);

        JLabel heading = new JLabel("All Students");
        heading.setFont(new Font("SansSerif", Font.BOLD, 21));
        heading.setForeground(textColor);

        JPanel search = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );
        search.setOpaque(false);

        searchField = new JTextField(18);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(220, 38));
        searchField.setBackground(new Color(39, 43, 67));
        searchField.setForeground(textColor);
        searchField.setCaretColor(Color.WHITE);
        searchField.setBorder(
            BorderFactory.createCompoundBorder(
                new LineBorder(borderColor, 1, true),
                new EmptyBorder(5, 9, 5, 9)
            )
        );

        JButton searchButton = createButton("Search", purple);
        JButton refreshButton = createButton(
            "Refresh", new Color(45, 145, 180)
        );

        searchButton.addActionListener(
            e -> loadStudents(searchField.getText().trim())
        );

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadStudents("");
        });

        searchField.addActionListener(
            e -> loadStudents(searchField.getText().trim())
        );

        search.add(searchField);
        search.add(searchButton);
        search.add(refreshButton);

        top.add(heading, BorderLayout.WEST);
        top.add(search, BorderLayout.EAST);

        String[] columns = {
            "ID",
            "Registration No.",
            "Full Name",
            "Email",
            "Phone",
            "Gender",
            "DOB",
            "Department",
            "Course",
            "Admission Date",
            "Academic Year",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );
        studentTable.setRowHeight(38);
        studentTable.setBackground(panel);
        studentTable.setForeground(textColor);
        studentTable.setGridColor(borderColor);
        studentTable.setSelectionBackground(
            new Color(78, 67, 145)
        );
        studentTable.setSelectionForeground(Color.WHITE);
        studentTable.setShowGrid(true);

        studentTable.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );
        studentTable.getTableHeader().setBackground(
            new Color(24, 27, 47)
        );
        studentTable.getTableHeader().setForeground(Color.WHITE);
        studentTable.getTableHeader().setPreferredSize(
            new Dimension(0, 42)
        );

        // Keep columns at their preferred widths.
        studentTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JScrollPane scroll = new JScrollPane(studentTable);
        scroll.getViewport().setBackground(panel);
        scroll.setBackground(panel);
        scroll.setBorder(
            BorderFactory.createLineBorder(borderColor)
        );

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 12, 5)
        );
        buttons.setOpaque(false);

        JButton add = createButton("+ Add Student", purple);
        JButton edit = createButton(
            "Edit Student", new Color(40, 150, 180)
        );
        JButton delete = createButton(
            "Delete Student", new Color(205, 75, 85)
        );

        add.addActionListener(e -> openStudentForm(false));
        edit.addActionListener(e -> openStudentForm(true));
        delete.addActionListener(e -> deleteStudent());

        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);

        main.add(top, BorderLayout.NORTH);
        main.add(scroll, BorderLayout.CENTER);
        main.add(buttons, BorderLayout.SOUTH);

        return main;
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(145, 40));
        button.setBorder(new EmptyBorder(8, 14, 8, 14));
        return button;
    }

    private void loadStudents(String keyword) {
        tableModel.setRowCount(0);

        String sql =
            "SELECT s.student_id, s.registration_number, s.full_name, s.email, " +
            "s.phone, s.gender, s.date_of_birth, d.department_name, c.course_name, " +
            "s.admission_date, s.academic_year, s.status FROM students s " +
            "LEFT JOIN departments d ON s.department_id=d.department_id " +
            "LEFT JOIN courses c ON s.course_id=c.course_id " +
            "WHERE s.registration_number LIKE ? OR s.full_name LIKE ? OR s.email LIKE ? " +
            "ORDER BY s.student_id DESC";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                String key = "%" + keyword + "%";

                ps.setString(1, key);
                ps.setString(2, key);
                ps.setString(3, key);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        tableModel.addRow(new Object[]{
                            rs.getInt("student_id"),
                            rs.getString("registration_number"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("gender"),
                            rs.getString("date_of_birth"),
                            rs.getString("department_name") == null
                                ? "Not Assigned"
                                : rs.getString("department_name"),
                            rs.getString("course_name") == null
                                ? "Not Assigned"
                                : rs.getString("course_name"),
                            rs.getString("admission_date"),
                            rs.getObject("academic_year"),
                            rs.getString("status")
                        });
                    }
                }
            }

            // Updated wider column sizes.
            int[] widths = {
                60, 170, 230, 260, 140, 100,
                130, 340, 360, 150, 140, 120
            };

            for (int i = 0; i < widths.length; i++) {
                studentTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
            }

        } catch (Exception ex) {
            showError(
                "Unable to load students: " + ex.getMessage()
            );
        }
    }

    private void openStudentForm(boolean editMode) {
        int row = studentTable.getSelectedRow();

        if (editMode && row < 0) {
            showError("Please select a student to edit.");
            return;
        }

        JTextField reg = new JTextField();
        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JTextField phone = new JTextField();

        JComboBox<String> gender = new JComboBox<>(
            new String[]{"Male", "Female", "Other"}
        );

        JTextField dob = new JTextField();

        JComboBox<DepartmentItem> department =
            new JComboBox<>();

        JComboBox<CourseItem> course =
            new JComboBox<>();

        JTextField admission = new JTextField();
        JTextField year = new JTextField();

        JComboBox<String> status = new JComboBox<>(
            new String[]{"Active", "Inactive", "Graduated"}
        );

        loadDepartments(department);

        department.addActionListener(e -> {
            DepartmentItem selected =
                (DepartmentItem) department.getSelectedItem();

            loadCourses(
                selected == null ? null : selected.id,
                course,
                null
            );
        });

        DepartmentItem initiallySelected =
            (DepartmentItem) department.getSelectedItem();

        if (initiallySelected != null) {
            loadCourses(initiallySelected.id, course, null);
        }

        Integer savedDepartmentId = null;
        Integer savedCourseId = null;

        if (editMode) {
            reg.setText(valueAt(row, 1));
            name.setText(valueAt(row, 2));
            email.setText(valueAt(row, 3));
            phone.setText(valueAt(row, 4));
            gender.setSelectedItem(valueAt(row, 5));
            dob.setText(valueAt(row, 6));
            admission.setText(valueAt(row, 9));
            year.setText(valueAt(row, 10));
            status.setSelectedItem(valueAt(row, 11));

            String query =
                "SELECT department_id, course_id FROM students WHERE student_id=?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(
                    1,
                    Integer.parseInt(valueAt(row, 0))
                );

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Object d = rs.getObject("department_id");
                        Object c = rs.getObject("course_id");

                        if (d != null) {
                            savedDepartmentId = ((Number) d).intValue();
                        }

                        if (c != null) {
                            savedCourseId = ((Number) c).intValue();
                        }
                    }
                }

            } catch (Exception ex) {
                showError(
                    "Unable to read student's department/course: "
                    + ex.getMessage()
                );
                return;
            }

            selectDepartment(department, savedDepartmentId);

            loadCourses(
                savedDepartmentId,
                course,
                savedCourseId
            );
        }

        JPanel form = new JPanel(
            new GridLayout(11, 2, 12, 12)
        );
        form.setBackground(panel);
        form.setBorder(new EmptyBorder(18, 18, 18, 18));

        addField(form, "Registration Number", reg);
        addField(form, "Full Name", name);
        addField(form, "Email", email);
        addField(form, "Phone", phone);
        addField(form, "Gender", gender);
        addField(form, "Date of Birth (YYYY-MM-DD)", dob);
        addField(form, "Department", department);
        addField(form, "Course", course);
        addField(form, "Admission Date (YYYY-MM-DD)", admission);
        addField(form, "Academic Year", year);
        addField(form, "Status", status);

        for (Component component : form.getComponents()) {
            if (component instanceof JLabel label) {
                label.setForeground(textColor);
                label.setFont(
                    new Font("SansSerif", Font.BOLD, 12)
                );

            } else if (component instanceof JTextField field) {
                field.setBackground(new Color(39, 43, 67));
                field.setForeground(textColor);
                field.setCaretColor(Color.WHITE);
                field.setBorder(
                    BorderFactory.createCompoundBorder(
                        new LineBorder(borderColor, 1, true),
                        new EmptyBorder(5, 8, 5, 8)
                    )
                );

            } else if (component instanceof JComboBox<?> combo) {
                combo.setBackground(new Color(39, 43, 67));
                combo.setForeground(textColor);
            }
        }

        int choice = JOptionPane.showConfirmDialog(
            this,
            form,
            editMode ? "Edit Student" : "Add New Student",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String registration = reg.getText().trim();
        String fullName = name.getText().trim();
        String mail = email.getText().trim();
        String phoneNo = phone.getText().trim();
        String genderValue = (String) gender.getSelectedItem();
        String dobValue = dob.getText().trim();
        String admissionValue = admission.getText().trim();
        String yearText = year.getText().trim();
        String statusValue = (String) status.getSelectedItem();

        DepartmentItem dep =
            (DepartmentItem) department.getSelectedItem();

        CourseItem crs =
            (CourseItem) course.getSelectedItem();

        if (registration.isEmpty()
                || fullName.isEmpty()
                || mail.isEmpty()) {
            showError(
                "Registration number, name and email are required."
            );
            return;
        }

        if (!mail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            showError("Please enter a valid email address.");
            return;
        }

        if (dep == null) {
            showError("Please select a department.");
            return;
        }

        if (crs == null) {
            showError(
                "No course is available for this department. Add a course first."
            );
            return;
        }

        try {
            if (!dobValue.isEmpty()) {
                Date.valueOf(dobValue);
            }

            if (!admissionValue.isEmpty()) {
                Date.valueOf(admissionValue);
            }

            Integer academicYear =
                yearText.isEmpty()
                    ? null
                    : Integer.valueOf(yearText);

            if (editMode) {
                updateStudent(
                    valueAt(row, 0),
                    registration,
                    fullName,
                    mail,
                    phoneNo,
                    genderValue,
                    dobValue,
                    dep.id,
                    crs.id,
                    admissionValue,
                    academicYear,
                    statusValue
                );

            } else {
                insertStudent(
                    registration,
                    fullName,
                    mail,
                    phoneNo,
                    genderValue,
                    dobValue,
                    dep.id,
                    crs.id,
                    admissionValue,
                    academicYear,
                    statusValue
                );
            }

        } catch (IllegalArgumentException ex) {
            showError(
                "Enter dates in YYYY-MM-DD format and academic year as a number."
            );
        }
    }

    private void loadDepartments(
        JComboBox<DepartmentItem> box
    ) {
        box.removeAllItems();

        String sql =
            "SELECT department_id, department_name FROM departments ORDER BY department_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                box.addItem(
                    new DepartmentItem(
                        rs.getInt(1),
                        rs.getString(2)
                    )
                );
            }

        } catch (Exception ex) {
            showError(
                "Unable to load departments: " + ex.getMessage()
            );
        }
    }

    private void loadCourses(
        Integer departmentId,
        JComboBox<CourseItem> box,
        Integer selectedId
    ) {
        box.removeAllItems();

        if (departmentId == null) {
            return;
        }

        String sql =
            "SELECT course_id, course_name FROM courses WHERE department_id=? ORDER BY course_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, departmentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CourseItem item = new CourseItem(
                        rs.getInt(1),
                        rs.getString(2)
                    );

                    box.addItem(item);

                    if (selectedId != null && item.id == selectedId) {
                        box.setSelectedItem(item);
                    }
                }
            }

        } catch (Exception ex) {
            showError(
                "Unable to load courses: " + ex.getMessage()
            );
        }
    }

    private void selectDepartment(
        JComboBox<DepartmentItem> box,
        Integer id
    ) {
        if (id == null) {
            return;
        }

        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).id == id) {
                box.setSelectedIndex(i);
                return;
            }
        }
    }

    private static class DepartmentItem {
        final int id;
        final String name;

        DepartmentItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private static class CourseItem {
        final int id;
        final String name;

        CourseItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private void addField(
        JPanel panel,
        String label,
        JComponent component
    ) {
        panel.add(new JLabel(label));
        panel.add(component);
    }

    private String valueAt(int row, int column) {
        Object value = studentTable.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void insertStudent(
        String reg,
        String name,
        String email,
        String phone,
        String gender,
        String dob,
        Integer department,
        Integer course,
        String admission,
        Integer year,
        String status
    ) {
        String sql =
            "INSERT INTO students (registration_number, full_name, email, phone, gender, " +
            "date_of_birth, department_id, course_id, admission_date, academic_year, status) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                setStudentParameters(
                    ps, reg, name, email, phone, gender, dob,
                    department, course, admission, year, status
                );

                ps.executeUpdate();

                JOptionPane.showMessageDialog(
                    this, "Student added successfully!"
                );

                loadStudents(searchField.getText().trim());
            }

        } catch (SQLException ex) {
            showError(
                "Unable to add student: " + ex.getMessage()
            );
        }
    }

    private void updateStudent(
        String id,
        String reg,
        String name,
        String email,
        String phone,
        String gender,
        String dob,
        Integer department,
        Integer course,
        String admission,
        Integer year,
        String status
    ) {
        String sql =
            "UPDATE students SET registration_number=?, full_name=?, email=?, phone=?, " +
            "gender=?, date_of_birth=?, department_id=?, course_id=?, admission_date=?, " +
            "academic_year=?, status=? WHERE student_id=?";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                setStudentParameters(
                    ps, reg, name, email, phone, gender, dob,
                    department, course, admission, year, status
                );

                ps.setInt(12, Integer.parseInt(id));
                ps.executeUpdate();

                JOptionPane.showMessageDialog(
                    this, "Student updated successfully!"
                );

                loadStudents(searchField.getText().trim());
            }

        } catch (SQLException ex) {
            showError(
                "Unable to update student: " + ex.getMessage()
            );
        }
    }

    private void setStudentParameters(
        PreparedStatement ps,
        String reg,
        String name,
        String email,
        String phone,
        String gender,
        String dob,
        Integer department,
        Integer course,
        String admission,
        Integer year,
        String status
    ) throws SQLException {
        ps.setString(1, reg);
        ps.setString(2, name);
        ps.setString(3, email);
        ps.setString(4, phone);
        ps.setString(5, gender);

        setDate(ps, 6, dob);

        if (department == null) {
            ps.setNull(7, Types.INTEGER);
        } else {
            ps.setInt(7, department);
        }

        if (course == null) {
            ps.setNull(8, Types.INTEGER);
        } else {
            ps.setInt(8, course);
        }

        setDate(ps, 9, admission);

        if (year == null) {
            ps.setNull(10, Types.INTEGER);
        } else {
            ps.setInt(10, year);
        }

        ps.setString(11, status);
    }

    private void setDate(
        PreparedStatement ps,
        int index,
        String value
    ) throws SQLException {
        if (value == null || value.trim().isEmpty()) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, Date.valueOf(value.trim()));
        }
    }

    private void deleteStudent() {
        int row = studentTable.getSelectedRow();

        if (row < 0) {
            showError("Please select a student to delete.");
            return;
        }

        String id = valueAt(row, 0);
        String name = valueAt(row, 2);

        int answer = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete " + name + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(
                "DELETE FROM students WHERE student_id=?"
            )) {
                ps.setInt(1, Integer.parseInt(id));
                ps.executeUpdate();

                JOptionPane.showMessageDialog(
                    this, "Student deleted successfully!"
                );

                loadStudents(searchField.getText().trim());
            }

        } catch (SQLException ex) {
            showError(
                "Unable to delete student: " + ex.getMessage()
            );
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this,
            message,
            "EduTrack",
            JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
            () -> new StudentManagement().setVisible(true)
        );
    }
}
