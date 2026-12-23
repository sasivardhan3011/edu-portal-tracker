
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CoursesManagement extends JFrame {

    private final Color navy = new Color(22, 26, 55);
    private final Color purple = new Color(105, 76, 220);
    private final Color background = new Color(246, 247, 252);

    private JTable courseTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public CoursesManagement() {

        setTitle("EduTrack | Courses Management");
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        loadCourses("");
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(navy);
        header.setBorder(new EmptyBorder(22, 30, 22, 30));

        JLabel title = new JLabel("Courses Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
            "Manage courses, departments and duration"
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

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel heading = new JLabel("All Courses");
        heading.setFont(new Font("SansSerif", Font.BOLD, 21));
        heading.setForeground(navy);

        JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );
        searchPanel.setOpaque(false);

        searchField = new JTextField(17);
        searchField.setPreferredSize(new Dimension(210, 38));

        JButton searchButton = createButton("Search", purple);
        JButton refreshButton = createButton(
            "Refresh", new Color(45, 145, 180)
        );

        searchButton.addActionListener(e ->
            loadCourses(searchField.getText().trim())
        );

        searchField.addActionListener(e ->
            loadCourses(searchField.getText().trim())
        );

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadCourses("");
        });

        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        top.add(heading, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);

        String[] columns = {
            "Course ID",
            "Course Name",
            "Course Code",
            "Department",
            "Duration (Years)"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        courseTable = new JTable(tableModel);
        courseTable.setRowHeight(34);
        courseTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        courseTable.setSelectionBackground(new Color(225, 218, 255));
        courseTable.setSelectionForeground(navy);

        courseTable.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );
        courseTable.getTableHeader().setBackground(navy);
        courseTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(courseTable);
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 12, 5)
        );
        buttons.setOpaque(false);

        JButton addButton = createButton(
            "+ Add Course", purple
        );

        JButton editButton = createButton(
            "Edit Course", new Color(40, 150, 180)
        );

        JButton deleteButton = createButton(
            "Delete Course", new Color(205, 75, 85)
        );

        addButton.addActionListener(e -> openCourseForm(false));
        editButton.addActionListener(e -> openCourseForm(true));
        deleteButton.addActionListener(e -> deleteCourse());

        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);

        main.add(top, BorderLayout.NORTH);
        main.add(scrollPane, BorderLayout.CENTER);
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
        button.setPreferredSize(new Dimension(140, 40));

        return button;
    }

    private void loadCourses(String keyword) {

        tableModel.setRowCount(0);

        String sql =
            "SELECT c.course_id, c.course_name, c.course_code, " +
            "d.department_name, c.duration_years " +
            "FROM courses c " +
            "LEFT JOIN departments d " +
            "ON c.department_id = d.department_id " +
            "WHERE c.course_name LIKE ? OR c.course_code LIKE ? " +
            "OR d.department_name LIKE ? " +
            "ORDER BY c.course_id DESC";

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
                            result.getInt("course_id"),
                            result.getString("course_name"),
                            result.getString("course_code"),
                            result.getString("department_name"),
                            result.getObject("duration_years")
                        };

                        tableModel.addRow(row);
                    }
                }
            }

        } catch (Exception e) {
            showError("Unable to load courses: " + e.getMessage());
        }
    }

    private void openCourseForm(boolean editMode) {

        int selectedRow = courseTable.getSelectedRow();

        if (editMode && selectedRow == -1) {
            showError("Please select a course to edit.");
            return;
        }

        JTextField nameField = new JTextField();
        JTextField codeField = new JTextField();
        JTextField durationField = new JTextField();

        JComboBox<DepartmentOption> departmentBox =
            new JComboBox<>();

        loadDepartments(departmentBox);

        if (editMode) {

            nameField.setText(getValue(selectedRow, 1));
            codeField.setText(getValue(selectedRow, 2));
            durationField.setText(getValue(selectedRow, 4));

            int departmentIndex = -1;

            String departmentName = getValue(selectedRow, 3);

            for (int i = 0; i < departmentBox.getItemCount(); i++) {

                DepartmentOption option = departmentBox.getItemAt(i);

                if (option.name.equals(departmentName)) {
                    departmentIndex = i;
                    break;
                }
            }

            departmentBox.setSelectedIndex(departmentIndex);
        }

        JPanel form = new JPanel(new GridLayout(4, 2, 12, 15));
        form.setBorder(new EmptyBorder(15, 15, 15, 15));

        form.add(new JLabel("Course Name"));
        form.add(nameField);

        form.add(new JLabel("Course Code"));
        form.add(codeField);

        form.add(new JLabel("Department"));
        form.add(departmentBox);

        form.add(new JLabel("Duration (Years)"));
        form.add(durationField);

        String title = editMode ? "Edit Course" : "Add New Course";

        int option = JOptionPane.showConfirmDialog(
            this,
            form,
            title,
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String code = codeField.getText().trim();
        String duration = durationField.getText().trim();

        DepartmentOption department =
            (DepartmentOption) departmentBox.getSelectedItem();

        if (name.isEmpty() || code.isEmpty() || duration.isEmpty()) {
            showError("Please fill in all required fields.");
            return;
        }

        int years;

        try {
            years = Integer.parseInt(duration);

            if (years <= 0) {
                showError("Duration must be a positive number.");
                return;
            }

        } catch (NumberFormatException e) {
            showError("Duration must be a valid number.");
            return;
        }

        if (editMode) {

            updateCourse(
                getValue(selectedRow, 0),
                name,
                code,
                department,
                years
            );

        } else {

            insertCourse(name, code, department, years);
        }
    }

    private void loadDepartments(
        JComboBox<DepartmentOption> departmentBox
    ) {

        departmentBox.removeAllItems();

        departmentBox.addItem(
            new DepartmentOption(null, "No Department")
        );

        String sql =
            "SELECT department_id, department_name " +
            "FROM departments ORDER BY department_name";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    departmentBox.addItem(
                        new DepartmentOption(
                            result.getInt("department_id"),
                            result.getString("department_name")
                        )
                    );
                }
            }

        } catch (Exception e) {
            showError("Unable to load departments: " + e.getMessage());
        }
    }

    private void insertCourse(
        String name,
        String code,
        DepartmentOption department,
        int years
    ) {

        String sql =
            "INSERT INTO courses " +
            "(course_name, course_code, department_id, duration_years) " +
            "VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                statement.setString(1, name);
                statement.setString(2, code);

                if (department == null || department.id == null) {
                    statement.setNull(3, Types.INTEGER);
                } else {
                    statement.setInt(3, department.id);
                }

                statement.setInt(4, years);

                statement.executeUpdate();

                JOptionPane.showMessageDialog(
                    this,
                    "Course added successfully!"
                );

                loadCourses(searchField.getText().trim());
            }

        } catch (SQLException e) {
            showError("Unable to add course: " + e.getMessage());
        }
    }

    private void updateCourse(
        String id,
        String name,
        String code,
        DepartmentOption department,
        int years
    ) {

        String sql =
            "UPDATE courses SET course_name=?, course_code=?, " +
            "department_id=?, duration_years=? WHERE course_id=?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                statement.setString(1, name);
                statement.setString(2, code);

                if (department == null || department.id == null) {
                    statement.setNull(3, Types.INTEGER);
                } else {
                    statement.setInt(3, department.id);
                }

                statement.setInt(4, years);
                statement.setInt(5, Integer.parseInt(id));

                statement.executeUpdate();

                JOptionPane.showMessageDialog(
                    this,
                    "Course updated successfully!"
                );

                loadCourses(searchField.getText().trim());
            }

        } catch (SQLException e) {
            showError("Unable to update course: " + e.getMessage());
        }
    }

    private void deleteCourse() {

        int selectedRow = courseTable.getSelectedRow();

        if (selectedRow == -1) {
            showError("Please select a course to delete.");
            return;
        }

        String id = getValue(selectedRow, 0);
        String name = getValue(selectedRow, 1);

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

        String sql = "DELETE FROM courses WHERE course_id = ?";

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
                    "Course deleted successfully!"
                );

                loadCourses(searchField.getText().trim());
            }

        } catch (SQLException e) {
            showError(
                "Unable to delete course. Check whether students are " +
                "assigned to this course.\n" + e.getMessage()
            );
        }
    }

    private String getValue(int row, int column) {

        Object value = courseTable.getValueAt(row, column);

        return value == null ? "" : value.toString();
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "EduTrack",
            JOptionPane.ERROR_MESSAGE
        );
    }

    private static class DepartmentOption {

        Integer id;
        String name;

        DepartmentOption(Integer id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new CoursesManagement().setVisible(true);
        });
    }
}
