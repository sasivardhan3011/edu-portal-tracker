
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;

public class CoursesManagement extends JFrame {

    // EduTrack dark theme colors
    private final Color BG = new Color(17, 19, 35);
    private final Color SIDEBAR = new Color(13, 15, 29);
    private final Color PANEL = new Color(31, 34, 55);
    private final Color PANEL_ALT = new Color(39, 43, 67);
    private final Color TEXT = new Color(242, 244, 255);
    private final Color MUTED = new Color(164, 171, 198);
    private final Color PURPLE = new Color(105, 76, 220);
    private final Color BLUE = new Color(39, 145, 210);
    private final Color RED = new Color(220, 65, 82);
    private final Color BORDER = new Color(58, 63, 91);

    private JTable courseTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public CoursesManagement() {

        setTitle("EduTrack | Courses Management");
        setSize(1250, 750);
        setMinimumSize(new Dimension(950, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);

        add(createHeader(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        loadCourses("");
    }

    // --------------------------------------------------
    // HEADER
    // --------------------------------------------------

    private JPanel createHeader() {

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(SIDEBAR);
        header.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("Courses Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Manage courses, departments and duration"
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        header.add(title);
        header.add(Box.createVerticalStrut(7));
        header.add(subtitle);

        return header;
    }

    // --------------------------------------------------
    // MAIN PANEL
    // --------------------------------------------------

    private JPanel createMainPanel() {

        JPanel main = new JPanel(new BorderLayout(15, 20));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Top section
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel heading = new JLabel("All Courses");
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        heading.setForeground(TEXT);

        JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );
        searchPanel.setOpaque(false);

        searchField = new JTextField(17);
        styleTextField(searchField);
        searchField.setPreferredSize(new Dimension(210, 40));

        JButton searchButton = createButton("Search", PURPLE);
        JButton refreshButton = createButton("Refresh", BLUE);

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

        // Courses table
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
        courseTable.setRowHeight(42);
        courseTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        courseTable.setForeground(TEXT);
        courseTable.setBackground(PANEL);
        courseTable.setSelectionBackground(PURPLE);
        courseTable.setSelectionForeground(Color.WHITE);
        courseTable.setGridColor(BORDER);
        courseTable.setShowGrid(true);
        courseTable.setIntercellSpacing(new Dimension(1, 1));
        courseTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        courseTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        courseTable.getTableHeader().setReorderingAllowed(false);
        courseTable.getTableHeader().setResizingAllowed(true);

        // Column widths
        int[] columnWidths = {110, 360, 160, 390, 160};

        for (int i = 0; i < columnWidths.length; i++) {
            courseTable.getColumnModel()
                       .getColumn(i)
                       .setPreferredWidth(columnWidths[i]);
        }

        // Header styling
        courseTable.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );
        courseTable.getTableHeader().setBackground(PANEL_ALT);
        courseTable.getTableHeader().setForeground(TEXT);
        courseTable.getTableHeader().setPreferredSize(
            new Dimension(0, 43)
        );

        // Cell styling
        DefaultTableCellRenderer renderer =
            new DefaultTableCellRenderer() {

                @Override
                public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column
                ) {

                    Component component =
                        super.getTableCellRendererComponent(
                            table, value, isSelected,
                            hasFocus, row, column
                        );

                    if (isSelected) {
                        component.setBackground(PURPLE);
                        component.setForeground(Color.WHITE);
                    } else {
                        component.setBackground(PANEL);
                        component.setForeground(TEXT);
                    }

                    setBorder(new EmptyBorder(0, 10, 0, 10));

                    return component;
                }
            };

        for (int i = 0; i < courseTable.getColumnCount(); i++) {
            courseTable.getColumnModel()
                       .getColumn(i)
                       .setCellRenderer(renderer);
        }

        JScrollPane scrollPane = new JScrollPane(courseTable);
        scrollPane.setBorder(
            BorderFactory.createLineBorder(BORDER)
        );
        scrollPane.getViewport().setBackground(PANEL);
        scrollPane.getHorizontalScrollBar().setBackground(PANEL);
        scrollPane.getVerticalScrollBar().setBackground(PANEL);
        scrollPane.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        // Bottom buttons
        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 12, 5)
        );
        buttons.setOpaque(false);

        JButton addButton = createButton("+ Add Course", PURPLE);
        JButton editButton = createButton("Edit Course", BLUE);
        JButton deleteButton = createButton("Delete Course", RED);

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

    // --------------------------------------------------
    // BUTTON STYLING
    // --------------------------------------------------

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(145, 42));

        return button;
    }

    // --------------------------------------------------
    // TEXT FIELD STYLING
    // --------------------------------------------------

    private void styleTextField(JTextField field) {

        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setForeground(TEXT);
        field.setBackground(PANEL_ALT);
        field.setCaretColor(Color.WHITE);
        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(8, 10, 8, 10)
            )
        );
    }

    // --------------------------------------------------
    // TABLE DATA
    // --------------------------------------------------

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

    // --------------------------------------------------
    // ADD / EDIT COURSE FORM
    // --------------------------------------------------

    private void openCourseForm(boolean editMode) {

        int selectedRow = courseTable.getSelectedRow();

        if (editMode && selectedRow == -1) {
            showError("Please select a course to edit.");
            return;
        }

        JTextField nameField = new JTextField();
        JTextField codeField = new JTextField();
        JTextField durationField = new JTextField();

        styleTextField(nameField);
        styleTextField(codeField);
        styleTextField(durationField);

        JComboBox<DepartmentOption> departmentBox =
            new JComboBox<>();

        departmentBox.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );
        departmentBox.setForeground(TEXT);
        departmentBox.setBackground(PANEL_ALT);

        loadDepartments(departmentBox);

        if (editMode) {

            nameField.setText(getValue(selectedRow, 1));
            codeField.setText(getValue(selectedRow, 2));
            durationField.setText(getValue(selectedRow, 4));

            int departmentIndex = -1;
            String departmentName = getValue(selectedRow, 3);

            for (int i = 0; i < departmentBox.getItemCount(); i++) {

                DepartmentOption option =
                    departmentBox.getItemAt(i);

                if (option.name.equals(departmentName)) {
                    departmentIndex = i;
                    break;
                }
            }

            departmentBox.setSelectedIndex(departmentIndex);
        }

        JPanel form = new JPanel(new GridLayout(4, 2, 12, 15));
        form.setBackground(PANEL);
        form.setBorder(new EmptyBorder(20, 20, 20, 20));

        addFormRow(form, "Course Name", nameField);
        addFormRow(form, "Course Code", codeField);
        addFormRow(form, "Department", departmentBox);
        addFormRow(form, "Duration (Years)", durationField);

        String title = editMode ? "Edit Course" : "Add New Course";

        int option = showDarkConfirmDialog(form, title);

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

    private void addFormRow(
        JPanel form,
        String labelText,
        JComponent component
    ) {

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(TEXT);

        form.add(label);
        form.add(component);
    }

    // --------------------------------------------------
    // DARK DIALOG
    // --------------------------------------------------

    private int showDarkConfirmDialog(Component content, String title) {

        UIManager.put("OptionPane.background", PANEL);
        UIManager.put("Panel.background", PANEL);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Button.background", PURPLE);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.focus", PANEL);

        return JOptionPane.showConfirmDialog(
            this,
            content,
            title,
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );
    }

    // --------------------------------------------------
    // LOAD DEPARTMENTS
    // --------------------------------------------------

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

    // --------------------------------------------------
    // INSERT COURSE
    // --------------------------------------------------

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
                    "Course added successfully!",
                    "EduTrack",
                    JOptionPane.INFORMATION_MESSAGE
                );

                loadCourses(searchField.getText().trim());
            }

        } catch (SQLException e) {
            showError("Unable to add course: " + e.getMessage());
        }
    }

    // --------------------------------------------------
    // UPDATE COURSE
    // --------------------------------------------------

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
                    "Course updated successfully!",
                    "EduTrack",
                    JOptionPane.INFORMATION_MESSAGE
                );

                loadCourses(searchField.getText().trim());
            }

        } catch (SQLException e) {
            showError("Unable to update course: " + e.getMessage());
        }
    }

    // --------------------------------------------------
    // DELETE COURSE
    // --------------------------------------------------

    private void deleteCourse() {

        int selectedRow = courseTable.getSelectedRow();

        if (selectedRow == -1) {
            showError("Please select a course to delete.");
            return;
        }

        String id = getValue(selectedRow, 0);
        String name = getValue(selectedRow, 1);

        UIManager.put("OptionPane.background", PANEL);
        UIManager.put("Panel.background", PANEL);
        UIManager.put("OptionPane.messageForeground", TEXT);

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
                    "Course deleted successfully!",
                    "EduTrack",
                    JOptionPane.INFORMATION_MESSAGE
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

    // --------------------------------------------------
    // HELPER METHODS
    // --------------------------------------------------

    private String getValue(int row, int column) {

        Object value = courseTable.getValueAt(row, column);

        return value == null ? "" : value.toString();
    }

    private void showError(String message) {

        UIManager.put("OptionPane.background", PANEL);
        UIManager.put("Panel.background", PANEL);
        UIManager.put("OptionPane.messageForeground", TEXT);

        JOptionPane.showMessageDialog(
            this,
            message,
            "EduTrack",
            JOptionPane.ERROR_MESSAGE
        );
    }

    // --------------------------------------------------
    // DEPARTMENT OPTION
    // --------------------------------------------------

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

    // --------------------------------------------------
    // MAIN METHOD
    // --------------------------------------------------

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new CoursesManagement().setVisible(true);
        });
    }
}
