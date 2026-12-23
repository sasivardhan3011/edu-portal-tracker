
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;

public class DepartmentManagement extends JFrame {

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

    private JTable departmentTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public DepartmentManagement() {

        setTitle("EduTrack | Department Management");
        setSize(1250, 750);
        setMinimumSize(new Dimension(950, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);

        add(createHeader(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        loadDepartments("");
    }

    // --------------------------------------------------
    // HEADER
    // --------------------------------------------------

    private JPanel createHeader() {

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(SIDEBAR);
        header.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("Department Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Manage academic departments and programmes"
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

        JLabel heading = new JLabel("All Departments");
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
            loadDepartments(searchField.getText().trim())
        );

        searchField.addActionListener(e ->
            loadDepartments(searchField.getText().trim())
        );

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadDepartments("");
        });

        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        top.add(heading, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);

        // Department table
        String[] columns = {
            "Department ID",
            "Department Name",
            "Department Code"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        departmentTable = new JTable(tableModel);

        departmentTable.setRowHeight(42);
        departmentTable.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );
        departmentTable.setForeground(TEXT);
        departmentTable.setBackground(PANEL);
        departmentTable.setSelectionBackground(PURPLE);
        departmentTable.setSelectionForeground(Color.WHITE);
        departmentTable.setGridColor(BORDER);
        departmentTable.setShowGrid(true);
        departmentTable.setIntercellSpacing(new Dimension(1, 1));
        departmentTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        departmentTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        departmentTable.getTableHeader().setReorderingAllowed(false);

        // Column widths
        int[] columnWidths = {150, 500, 250};

        for (int i = 0; i < columnWidths.length; i++) {
            departmentTable.getColumnModel()
                           .getColumn(i)
                           .setPreferredWidth(columnWidths[i]);
        }

        // Header styling
        departmentTable.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );
        departmentTable.getTableHeader().setBackground(PANEL_ALT);
        departmentTable.getTableHeader().setForeground(TEXT);
        departmentTable.getTableHeader().setPreferredSize(
            new Dimension(0, 43)
        );

        // Table cell styling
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
                            table,
                            value,
                            isSelected,
                            hasFocus,
                            row,
                            column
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

        for (int i = 0; i < departmentTable.getColumnCount(); i++) {
            departmentTable.getColumnModel()
                           .getColumn(i)
                           .setCellRenderer(renderer);
        }

        JScrollPane scrollPane = new JScrollPane(departmentTable);
        scrollPane.setBorder(
            BorderFactory.createLineBorder(BORDER)
        );
        scrollPane.getViewport().setBackground(PANEL);
        scrollPane.getHorizontalScrollBar().setBackground(PANEL);
        scrollPane.getVerticalScrollBar().setBackground(PANEL);
        scrollPane.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        // Bottom action buttons
        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 12, 5)
        );
        buttons.setOpaque(false);

        JButton addButton = createButton(
            "+ Add Department", PURPLE
        );

        JButton editButton = createButton(
            "Edit Department", BLUE
        );

        JButton deleteButton = createButton(
            "Delete Department", RED
        );

        addButton.addActionListener(e -> openDepartmentForm(false));
        editButton.addActionListener(e -> openDepartmentForm(true));
        deleteButton.addActionListener(e -> deleteDepartment());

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
        button.setPreferredSize(new Dimension(165, 42));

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
    // LOAD DEPARTMENTS
    // --------------------------------------------------

    private void loadDepartments(String keyword) {

        tableModel.setRowCount(0);

        String sql =
            "SELECT department_id, department_name, department_code " +
            "FROM departments " +
            "WHERE department_name LIKE ? OR department_code LIKE ? " +
            "ORDER BY department_id";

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

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {

                        Object[] row = {
                            result.getInt("department_id"),
                            result.getString("department_name"),
                            result.getString("department_code")
                        };

                        tableModel.addRow(row);
                    }
                }
            }

        } catch (Exception e) {
            showError(
                "Unable to load departments: " + e.getMessage()
            );
        }
    }

    // --------------------------------------------------
    // ADD / EDIT DEPARTMENT FORM
    // --------------------------------------------------

    private void openDepartmentForm(boolean editMode) {

        int selectedRow = departmentTable.getSelectedRow();

        if (editMode && selectedRow == -1) {
            showError("Please select a department to edit.");
            return;
        }

        JTextField nameField = new JTextField();
        JTextField codeField = new JTextField();

        styleTextField(nameField);
        styleTextField(codeField);

        if (editMode) {

            nameField.setText(getValue(selectedRow, 1));
            codeField.setText(getValue(selectedRow, 2));
        }

        JPanel form = new JPanel(new GridLayout(2, 2, 12, 15));
        form.setBackground(PANEL);
        form.setBorder(new EmptyBorder(20, 20, 20, 20));

        addFormRow(form, "Department Name", nameField);
        addFormRow(form, "Department Code", codeField);

        String title = editMode
            ? "Edit Department"
            : "Add New Department";

        int option = showDarkConfirmDialog(form, title);

        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String code = codeField.getText().trim();

        if (name.isEmpty() || code.isEmpty()) {
            showError("Please fill in all required fields.");
            return;
        }

        if (!code.matches("[A-Za-z0-9-]+")) {
            showError(
                "Department code can contain letters, numbers and hyphens only."
            );
            return;
        }

        if (editMode) {

            updateDepartment(
                getValue(selectedRow, 0),
                name,
                code
            );

        } else {

            insertDepartment(name, code);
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
    // INSERT DEPARTMENT
    // --------------------------------------------------

    private void insertDepartment(String name, String code) {

        String sql =
            "INSERT INTO departments " +
            "(department_name, department_code) VALUES (?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                statement.setString(1, name);
                statement.setString(2, code);

                statement.executeUpdate();

                JOptionPane.showMessageDialog(
                    this,
                    "Department added successfully!",
                    "EduTrack",
                    JOptionPane.INFORMATION_MESSAGE
                );

                loadDepartments(searchField.getText().trim());
            }

        } catch (SQLException e) {
            showError(
                "Unable to add department. Check whether the department " +
                "name or code already exists.\n" + e.getMessage()
            );
        }
    }

    // --------------------------------------------------
    // UPDATE DEPARTMENT
    // --------------------------------------------------

    private void updateDepartment(
        String id,
        String name,
        String code
    ) {

        String sql =
            "UPDATE departments SET department_name=?, " +
            "department_code=? WHERE department_id=?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                statement.setString(1, name);
                statement.setString(2, code);
                statement.setInt(3, Integer.parseInt(id));

                statement.executeUpdate();

                JOptionPane.showMessageDialog(
                    this,
                    "Department updated successfully!",
                    "EduTrack",
                    JOptionPane.INFORMATION_MESSAGE
                );

                loadDepartments(searchField.getText().trim());
            }

        } catch (SQLException e) {
            showError(
                "Unable to update department: " + e.getMessage()
            );
        }
    }

    // --------------------------------------------------
    // DELETE DEPARTMENT
    // --------------------------------------------------

    private void deleteDepartment() {

        int selectedRow = departmentTable.getSelectedRow();

        if (selectedRow == -1) {
            showError("Please select a department to delete.");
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

        String sql =
            "DELETE FROM departments WHERE department_id = ?";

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
                    "Department deleted successfully!",
                    "EduTrack",
                    JOptionPane.INFORMATION_MESSAGE
                );

                loadDepartments(searchField.getText().trim());
            }

        } catch (SQLException e) {

            showError(
                "This department may be assigned to existing courses " +
                "or students. Reassign those records before deleting.\n" +
                e.getMessage()
            );
        }
    }

    // --------------------------------------------------
    // HELPER METHODS
    // --------------------------------------------------

    private String getValue(int row, int column) {

        Object value = departmentTable.getValueAt(row, column);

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
    // MAIN METHOD
    // --------------------------------------------------

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new DepartmentManagement().setVisible(true);
        });
    }
}
