
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class StudentManagement extends JFrame {

    private final Color navy = new Color(22, 26, 55);
    private final Color purple = new Color(105, 76, 220);
    private final Color background = new Color(246, 247, 252);

    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public StudentManagement() {

        setTitle("EduTrack | Student Management");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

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

        JLabel subtitle = new JLabel("Manage student information and records");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(new Color(205, 210, 235));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);

        return header;
    }

    private JPanel createMainPanel() {

        JPanel main = new JPanel(new BorderLayout(15, 20));
        main.setBackground(background);
        main.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);

        JLabel sectionTitle = new JLabel("All Students");
        sectionTitle.setFont(new Font("SansSerif", Font.BOLD, 21));
        sectionTitle.setForeground(navy);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchPanel.setOpaque(false);

        searchField = new JTextField(18);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(220, 38));

        JButton searchButton = createButton("Search", purple);
        JButton refreshButton = createButton("Refresh", new Color(45, 145, 180));

        searchButton.addActionListener(e ->
            loadStudents(searchField.getText().trim())
        );

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadStudents("");
        });

        searchField.addActionListener(e ->
            loadStudents(searchField.getText().trim())
        );

        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        topPanel.add(sectionTitle, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);

        String[] columns = {
            "ID",
            "Registration No.",
            "Full Name",
            "Email",
            "Phone",
            "Gender",
            "DOB",
            "Department ID",
            "Course ID",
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
        studentTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        studentTable.setRowHeight(32);
        studentTable.setSelectionBackground(new Color(225, 218, 255));
        studentTable.setSelectionForeground(navy);
        studentTable.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );
        studentTable.getTableHeader().setBackground(navy);
        studentTable.getTableHeader().setForeground(Color.WHITE);
        studentTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createLineBorder(
            new Color(225, 227, 238)
        ));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        buttonPanel.setOpaque(false);

        JButton addButton = createButton(" + Add Student", purple);
        JButton editButton = createButton("Edit Student", new Color(40, 150, 180));
        JButton deleteButton = createButton("Delete Student", new Color(205, 75, 85));

        addButton.addActionListener(e -> openStudentForm(false));
        editButton.addActionListener(e -> openStudentForm(true));
        deleteButton.addActionListener(e -> deleteStudent());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        main.add(topPanel, BorderLayout.NORTH);
        main.add(scrollPane, BorderLayout.CENTER);
        main.add(buttonPanel, BorderLayout.SOUTH);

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
        button.setPreferredSize(new Dimension(135, 38));

        return button;
    }

    private void loadStudents(String keyword) {

        tableModel.setRowCount(0);

        String sql =
            "SELECT student_id, registration_number, full_name, email, " +
            "phone, gender, date_of_birth, department_id, course_id, " +
            "admission_date, academic_year, status " +
            "FROM students " +
            "WHERE registration_number LIKE ? OR full_name LIKE ? " +
            "OR email LIKE ? ORDER BY student_id DESC";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                String search = "%" + keyword + "%";

                statement.setString(1, search);
                statement.setString(2, search);
                statement.setString(3, search);

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {

                        Object[] row = {
                            result.getInt("student_id"),
                            result.getString("registration_number"),
                            result.getString("full_name"),
                            result.getString("email"),
                            result.getString("phone"),
                            result.getString("gender"),
                            result.getString("date_of_birth"),
                            result.getObject("department_id"),
                            result.getObject("course_id"),
                            result.getString("admission_date"),
                            result.getString("academic_year"),
                            result.getString("status")
                        };

                        tableModel.addRow(row);
                    }
                }
            }

            setColumnWidths();

        } catch (Exception e) {
            showError("Unable to load students: " + e.getMessage());
        }
    }

    private void setColumnWidths() {

        int[] widths = {
            50, 120, 150, 180, 110, 80,
            100, 100, 80, 110, 110, 90
        };

        for (int i = 0; i < widths.length; i++) {
            studentTable.getColumnModel()
                .getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private void openStudentForm(boolean editMode) {

        int selectedRow = studentTable.getSelectedRow();

        if (editMode && selectedRow == -1) {
            showError("Please select a student to edit.");
            return;
        }

        JTextField registrationField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JComboBox<String> genderBox = new JComboBox<>(
            new String[]{"Male", "Female", "Other"}
        );
        JTextField dobField = new JTextField();
        JTextField departmentField = new JTextField();
        JTextField courseField = new JTextField();
        JTextField admissionField = new JTextField();
        JTextField yearField = new JTextField();

        JComboBox<String> statusBox = new JComboBox<>(
            new String[]{"Active", "Inactive", "Graduated"}
        );

        if (editMode) {

            registrationField.setText(
                getValue(selectedRow, 1)
            );

            nameField.setText(getValue(selectedRow, 2));
            emailField.setText(getValue(selectedRow, 3));
            phoneField.setText(getValue(selectedRow, 4));

            genderBox.setSelectedItem(getValue(selectedRow, 5));

            dobField.setText(getValue(selectedRow, 6));
            departmentField.setText(getValue(selectedRow, 7));
            courseField.setText(getValue(selectedRow, 8));
            admissionField.setText(getValue(selectedRow, 9));
            yearField.setText(getValue(selectedRow, 10));

            statusBox.setSelectedItem(getValue(selectedRow, 11));
        }

        JPanel form = new JPanel(new GridLayout(11, 2, 12, 12));
        form.setBorder(new EmptyBorder(15, 15, 15, 15));

        addFormField(form, "Registration Number", registrationField);
        addFormField(form, "Full Name", nameField);
        addFormField(form, "Email", emailField);
        addFormField(form, "Phone", phoneField);
        addFormField(form, "Gender", genderBox);
        addFormField(form, "Date of Birth (YYYY-MM-DD)", dobField);
        addFormField(form, "Department ID (optional)", departmentField);
        addFormField(form, "Course ID (optional)", courseField);
        addFormField(form, "Admission Date (YYYY-MM-DD)", admissionField);
        addFormField(form, "Academic Year", yearField);
        addFormField(form, "Status", statusBox);

        String dialogTitle = editMode ? "Edit Student" : "Add New Student";

        int option = JOptionPane.showConfirmDialog(
            this,
            form,
            dialogTitle,
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String registration = registrationField.getText().trim();
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String gender = (String) genderBox.getSelectedItem();
        String dob = dobField.getText().trim();
        String department = departmentField.getText().trim();
        String course = courseField.getText().trim();
        String admission = admissionField.getText().trim();
        String academicYear = yearField.getText().trim();
        String status = (String) statusBox.getSelectedItem();

        if (registration.isEmpty() || name.isEmpty() || email.isEmpty()) {
            showError("Registration number, name and email are required.");
            return;
        }

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            showError("Please enter a valid email address.");
            return;
        }

        try {
            if (!dob.isEmpty()) {
                Date.valueOf(dob);
            }

            if (!admission.isEmpty()) {
                Date.valueOf(admission);
            }

            Integer departmentId = parseOptionalId(department);
            Integer courseId = parseOptionalId(course);

            if (editMode) {
                updateStudent(
                    getValue(selectedRow, 0),
                    registration, name, email, phone, gender,
                    dob, departmentId, courseId, admission,
                    academicYear, status
                );
            } else {
                insertStudent(
                    registration, name, email, phone, gender,
                    dob, departmentId, courseId, admission,
                    academicYear, status
                );
            }

        } catch (IllegalArgumentException e) {
            showError("Enter dates in YYYY-MM-DD format and valid numeric IDs.");
        }
    }

    private void addFormField(
        JPanel panel,
        String label,
        JComponent component
    ) {

        panel.add(new JLabel(label));
        panel.add(component);
    }

    private String getValue(int row, int column) {

        Object value = studentTable.getValueAt(row, column);

        return value == null ? "" : value.toString();
    }

    private Integer parseOptionalId(String value) {

        if (value.isEmpty()) {
            return null;
        }

        int id = Integer.parseInt(value);

        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive.");
        }

        return id;
    }

    private void insertStudent(
        String registration,
        String name,
        String email,
        String phone,
        String gender,
        String dob,
        Integer department,
        Integer course,
        String admission,
        String year,
        String status
    ) {

        String sql =
            "INSERT INTO students " +
            "(registration_number, full_name, email, phone, gender, " +
            "date_of_birth, department_id, course_id, admission_date, " +
            "academic_year, status) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                setStudentParameters(
                    statement, registration, name, email, phone,
                    gender, dob, department, course, admission, year, status
                );

                statement.executeUpdate();

                JOptionPane.showMessageDialog(
                    this,
                    "Student added successfully!"
                );

                loadStudents(searchField.getText().trim());
            }

        } catch (SQLException e) {
            showError("Unable to add student: " + e.getMessage());
        }
    }

    private void updateStudent(
        String id,
        String registration,
        String name,
        String email,
        String phone,
        String gender,
        String dob,
        Integer department,
        Integer course,
        String admission,
        String year,
        String status
    ) {

        String sql =
            "UPDATE students SET registration_number=?, full_name=?, " +
            "email=?, phone=?, gender=?, date_of_birth=?, " +
            "department_id=?, course_id=?, admission_date=?, " +
            "academic_year=?, status=? WHERE student_id=?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                setStudentParameters(
                    statement, registration, name, email, phone,
                    gender, dob, department, course, admission, year, status
                );

                statement.setInt(12, Integer.parseInt(id));

                statement.executeUpdate();

                JOptionPane.showMessageDialog(
                    this,
                    "Student updated successfully!"
                );

                loadStudents(searchField.getText().trim());
            }

        } catch (SQLException e) {
            showError("Unable to update student: " + e.getMessage());
        }
    }

    private void setStudentParameters(
        PreparedStatement statement,
        String registration,
        String name,
        String email,
        String phone,
        String gender,
        String dob,
        Integer department,
        Integer course,
        String admission,
        String year,
        String status
    ) throws SQLException {

        statement.setString(1, registration);
        statement.setString(2, name);
        statement.setString(3, email);
        statement.setString(4, phone);
        statement.setString(5, gender);

        setDateParameter(statement, 6, dob);

        if (department == null) {
            statement.setNull(7, Types.INTEGER);
        } else {
            statement.setInt(7, department);
        }

        if (course == null) {
            statement.setNull(8, Types.INTEGER);
        } else {
            statement.setInt(8, course);
        }

        setDateParameter(statement, 9, admission);

        if (year.isEmpty()) {
            statement.setNull(10, Types.INTEGER);
        } else {
            statement.setInt(10, Integer.parseInt(year));
        }

        statement.setString(11, status);
    }

    private void setDateParameter(
        PreparedStatement statement,
        int index,
        String value
    ) throws SQLException {

        if (value.isEmpty()) {
            statement.setNull(index, Types.DATE);
        } else {
            statement.setDate(index, Date.valueOf(value));
        }
    }

    private void deleteStudent() {

        int selectedRow = studentTable.getSelectedRow();

        if (selectedRow == -1) {
            showError("Please select a student to delete.");
            return;
        }

        String id = getValue(selectedRow, 0);
        String name = getValue(selectedRow, 2);

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete " + name + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM students WHERE student_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                statement.setInt(1, Integer.parseInt(id));
                statement.executeUpdate();

                JOptionPane.showMessageDialog(
                    this,
                    "Student deleted successfully!"
                );

                loadStudents(searchField.getText().trim());
            }

        } catch (SQLException e) {
            showError("Unable to delete student: " + e.getMessage());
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

        SwingUtilities.invokeLater(() -> {
            new StudentManagement().setVisible(true);
        });
    }
}
