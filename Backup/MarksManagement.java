
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class MarksManagement extends JFrame {

    // EduTrack dark theme
    private final Color BG = new Color(17, 19, 35);
    private final Color SIDEBAR = new Color(13, 15, 29);
    private final Color PANEL = new Color(31, 34, 55);
    private final Color PANEL_ALT = new Color(39, 43, 67);
    private final Color TEXT = new Color(242, 244, 255);
    private final Color MUTED = new Color(164, 171, 198);
    private final Color PURPLE = new Color(105, 76, 220);
    private final Color BLUE = new Color(39, 145, 210);
    private final Color GREEN = new Color(43, 170, 120);
    private final Color RED = new Color(220, 65, 82);
    private final Color ORANGE = new Color(232, 153, 43);
    private final Color BORDER = new Color(58, 63, 91);

    private JTable marksTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private JLabel totalLabel;
    private JLabel averageLabel;
    private JLabel highestLabel;

    public MarksManagement() {

        setTitle("EduTrack | Marks Management");
        setSize(1300, 780);
        setMinimumSize(new Dimension(1050, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);

        add(createHeader(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        refreshData("");
    }

    // HEADER

    private JPanel createHeader() {

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(SIDEBAR);
        header.setBorder(new EmptyBorder(24, 30, 24, 30));

        JLabel title = new JLabel("Marks Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Manage examination results and student performance"
        );

        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        header.add(title);
        header.add(Box.createVerticalStrut(7));
        header.add(subtitle);

        return header;
    }

    // MAIN PANEL

    private JPanel createMainPanel() {

        JPanel main = new JPanel(new BorderLayout(15, 18));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(22, 28, 22, 28));

        // Heading and search controls
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel heading = new JLabel("Student Examination Results");
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        heading.setForeground(TEXT);

        JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 9, 0)
        );
        searchPanel.setOpaque(false);

        searchField = new JTextField(15);
        styleTextField(searchField);
        searchField.setPreferredSize(new Dimension(190, 40));

        JButton searchButton = createButton("Search", PURPLE);
        JButton refreshButton = createButton("Refresh", BLUE);

        searchButton.addActionListener(e ->
            refreshData(searchField.getText().trim())
        );

        searchField.addActionListener(e ->
            refreshData(searchField.getText().trim())
        );

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            refreshData("");
        });

        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        top.add(heading, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);

        // Table columns
        String[] columns = {
            "Mark ID",
            "Registration No.",
            "Student Name",
            "Subject",
            "Total Marks",
            "Obtained Marks",
            "Percentage",
            "Grade",
            "Exam Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        marksTable = new JTable(tableModel);

        marksTable.setRowHeight(43);
        marksTable.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        marksTable.setForeground(TEXT);
        marksTable.setBackground(PANEL);
        marksTable.setSelectionBackground(PURPLE);
        marksTable.setSelectionForeground(Color.WHITE);
        marksTable.setGridColor(BORDER);
        marksTable.setShowGrid(true);
        marksTable.setIntercellSpacing(new Dimension(1, 1));

        marksTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        // Allow horizontal scrolling instead of squeezing columns.
        marksTable.setAutoResizeMode(
            JTable.AUTO_RESIZE_OFF
        );

        marksTable.getTableHeader().setReorderingAllowed(false);

        // Column widths
        int[] widths = {
            90,   // Mark ID
            190,  // Registration No.
            300,  // Student Name
            190,  // Subject
            125,  // Total Marks
            145,  // Obtained Marks
            130,  // Percentage
            90,   // Grade
            130   // Exam Date
        };

        for (int i = 0; i < widths.length; i++) {

            marksTable.getColumnModel()
                      .getColumn(i)
                      .setPreferredWidth(widths[i]);
        }

        // Table header
        marksTable.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        marksTable.getTableHeader().setBackground(PANEL_ALT);
        marksTable.getTableHeader().setForeground(TEXT);

        marksTable.getTableHeader().setPreferredSize(
            new Dimension(0, 43)
        );

        // Table cell renderer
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

                        // Grade colors
                        if (column == 7 && value != null) {

                            String grade = value.toString();

                            if (grade.equals("A+") ||
                                grade.equals("A")) {

                                component.setForeground(
                                    new Color(80, 220, 160)
                                );

                            } else if (grade.equals("B") ||
                                       grade.equals("C")) {

                                component.setForeground(
                                    new Color(255, 190, 85)
                                );

                            } else if (grade.equals("D") ||
                                       grade.equals("E") ||
                                       grade.equals("F")) {

                                component.setForeground(
                                    new Color(255, 105, 115)
                                );
                            }
                        }
                    }

                    setBorder(
                        new EmptyBorder(0, 10, 0, 10)
                    );

                    return component;
                }
            };

        for (int i = 0; i < marksTable.getColumnCount(); i++) {

            marksTable.getColumnModel()
                      .getColumn(i)
                      .setCellRenderer(renderer);
        }

        // Scroll pane with horizontal scrolling
        JScrollPane scrollPane = new JScrollPane(marksTable);

        scrollPane.setBorder(
            BorderFactory.createLineBorder(BORDER)
        );

        scrollPane.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        scrollPane.setVerticalScrollBarPolicy(
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        scrollPane.getViewport().setBackground(PANEL);

        scrollPane.getHorizontalScrollBar().setBackground(PANEL);
        scrollPane.getVerticalScrollBar().setBackground(PANEL);

        // Summary cards
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);

        bottom.setLayout(
            new BoxLayout(bottom, BoxLayout.Y_AXIS)
        );

        JPanel summary = new JPanel(
            new GridLayout(1, 3, 12, 0)
        );

        summary.setOpaque(false);

        totalLabel = createValueLabel();
        averageLabel = createValueLabel();
        highestLabel = createValueLabel();

        summary.add(createSummaryCard(
            "Total Results", totalLabel, PURPLE
        ));

        summary.add(createSummaryCard(
            "Average Percentage", averageLabel, BLUE
        ));

        summary.add(createSummaryCard(
            "Highest Percentage", highestLabel, GREEN
        ));

        // Action buttons
        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 12, 12)
        );

        buttons.setOpaque(false);

        JButton addButton = createButton(
            "+ Add Marks", PURPLE
        );

        JButton editButton = createButton(
            "Edit Marks", BLUE
        );

        JButton deleteButton = createButton(
            "Delete Marks", RED
        );

        addButton.setPreferredSize(new Dimension(180, 42));
        editButton.setPreferredSize(new Dimension(165, 42));
        deleteButton.setPreferredSize(new Dimension(155, 42));

        addButton.addActionListener(e ->
            openMarksForm(false)
        );

        editButton.addActionListener(e ->
            openMarksForm(true)
        );

        deleteButton.addActionListener(e ->
            deleteMarks()
        );

        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);

        bottom.add(summary);
        bottom.add(buttons);

        main.add(top, BorderLayout.NORTH);
        main.add(scrollPane, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        return main;
    }

    // SUMMARY CARDS

    private JLabel createValueLabel() {

        JLabel label = new JLabel("0");

        label.setFont(
            new Font("SansSerif", Font.BOLD, 25)
        );

        label.setForeground(TEXT);

        return label;
    }

    private JPanel createSummaryCard(
        String title,
        JLabel value,
        Color accent
    ) {

        JPanel card = new JPanel(
            new BorderLayout(5, 10)
        );

        card.setBackground(PANEL);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                    0, 4, 0, 0, accent
                ),
                new EmptyBorder(13, 15, 13, 15)
            )
        );

        JLabel heading = new JLabel(title);

        heading.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        heading.setForeground(MUTED);

        card.add(heading, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    // BUTTON STYLING

    private JButton createButton(
        String text,
        Color color
    ) {

        JButton button = new JButton(text);

        button.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        button.setPreferredSize(
            new Dimension(125, 40)
        );

        return button;
    }

    // TEXT FIELD STYLING

    private void styleTextField(JTextField field) {

        field.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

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

    // REFRESH DATA

    private void refreshData(String keyword) {

        loadMarks(keyword);
        loadSummary();
    }

    // LOAD MARKS

    private void loadMarks(String keyword) {

        tableModel.setRowCount(0);

        String sql =
            "SELECT m.mark_id, s.registration_number, s.full_name, " +
            "m.subject_name, m.total_marks, m.obtained_marks, " +
            "m.exam_date " +
            "FROM marks m " +
            "JOIN students s ON m.student_id = s.student_id " +
            "WHERE s.registration_number LIKE ? " +
            "OR s.full_name LIKE ? " +
            "OR m.subject_name LIKE ? " +
            "OR CAST(m.exam_date AS CHAR) LIKE ? " +
            "ORDER BY m.exam_date DESC, m.mark_id DESC";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {

                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                String search = "%" + keyword + "%";

                for (int i = 1; i <= 4; i++) {
                    statement.setString(i, search);
                }

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {

                        double total =
                            result.getDouble("total_marks");

                        double obtained =
                            result.getDouble("obtained_marks");

                        double percentage = total > 0
                            ? (obtained / total) * 100
                            : 0;

                        Object[] row = {

                            result.getInt("mark_id"),
                            result.getString("registration_number"),
                            result.getString("full_name"),
                            result.getString("subject_name"),
                            total,
                            obtained,
                            String.format("%.2f%%", percentage),
                            calculateGrade(percentage),
                            result.getDate("exam_date")
                        };

                        tableModel.addRow(row);
                    }
                }
            }

        } catch (Exception e) {

            showError(
                "Unable to load marks: " + e.getMessage()
            );
        }
    }

    // SUMMARY

    private void loadSummary() {

        String sql =
            "SELECT COUNT(*) AS total, " +
            "COALESCE(AVG(obtained_marks / total_marks * 100), 0) AS avg_percentage, " +
            "COALESCE(MAX(obtained_marks / total_marks * 100), 0) AS highest_percentage " +
            "FROM marks WHERE total_marks > 0";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return;
            }

            try (Statement statement =
                     connection.createStatement();

                 ResultSet result =
                     statement.executeQuery(sql)) {

                if (result.next()) {

                    totalLabel.setText(
                        String.valueOf(
                            result.getInt("total")
                        )
                    );

                    averageLabel.setText(
                        String.format(
                            "%.2f%%",
                            result.getDouble("avg_percentage")
                        )
                    );

                    highestLabel.setText(
                        String.format(
                            "%.2f%%",
                            result.getDouble("highest_percentage")
                        )
                    );
                }
            }

        } catch (Exception e) {

            showError(
                "Unable to load summary: " + e.getMessage()
            );
        }
    }

    // ADD / EDIT MARKS FORM

    private void openMarksForm(boolean editMode) {

        int selectedRow = marksTable.getSelectedRow();

        if (editMode && selectedRow == -1) {

            showError(
                "Please select a marks record to edit."
            );

            return;
        }

        JComboBox<StudentOption> studentBox =
            new JComboBox<>();

        JTextField subjectField = new JTextField();
        JTextField totalField = new JTextField();
        JTextField obtainedField = new JTextField();

        JTextField dateField = new JTextField(
            LocalDate.now().toString()
        );

        loadStudents(studentBox);

        if (studentBox.getItemCount() == 0) {

            showError(
                "Please add a student before entering marks."
            );

            return;
        }

        if (editMode) {

            String registration =
                getValue(selectedRow, 1);

            for (int i = 0; i < studentBox.getItemCount(); i++) {

                StudentOption student =
                    studentBox.getItemAt(i);

                if (student.registration.equals(registration)) {

                    studentBox.setSelectedIndex(i);
                    break;
                }
            }

            subjectField.setText(
                getValue(selectedRow, 3)
            );

            totalField.setText(
                getValue(selectedRow, 4)
            );

            obtainedField.setText(
                getValue(selectedRow, 5)
            );

            dateField.setText(
                getValue(selectedRow, 8)
            );
        }

        // Style form controls
        styleTextField(subjectField);
        styleTextField(totalField);
        styleTextField(obtainedField);
        styleTextField(dateField);

        styleComboBox(studentBox);

        JPanel form = new JPanel(
            new GridLayout(5, 2, 12, 13)
        );

        form.setBackground(PANEL);

        form.setBorder(
            new EmptyBorder(20, 20, 20, 20)
        );

        addFormRow(form, "Select Student", studentBox);
        addFormRow(form, "Subject Name", subjectField);
        addFormRow(form, "Total Marks", totalField);
        addFormRow(form, "Obtained Marks", obtainedField);

        addFormRow(
            form,
            "Exam Date (YYYY-MM-DD)",
            dateField
        );

        String title = editMode
            ? "Edit Marks"
            : "Add Student Marks";

        int option = showDarkConfirmDialog(form, title);

        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        StudentOption student =
            (StudentOption) studentBox.getSelectedItem();

        String subject =
            subjectField.getText().trim();

        if (student == null || subject.isEmpty()) {

            showError(
                "Please select a student and enter a subject."
            );

            return;
        }

        double total;
        double obtained;

        try {

            total = Double.parseDouble(
                totalField.getText().trim()
            );

            obtained = Double.parseDouble(
                obtainedField.getText().trim()
            );

            if (total <= 0 ||
                obtained < 0 ||
                obtained > total) {

                showError(
                    "Total marks must be positive, and obtained marks " +
                    "must be between 0 and total marks."
                );

                return;
            }

        } catch (NumberFormatException e) {

            showError("Enter valid numeric marks.");
            return;
        }

        Date examDate;

        try {

            examDate = Date.valueOf(
                dateField.getText().trim()
            );

            if (examDate.toLocalDate()
                    .isAfter(LocalDate.now())) {

                showError(
                    "Exam date cannot be in the future."
                );

                return;
            }

        } catch (IllegalArgumentException e) {

            showError(
                "Enter a valid date in YYYY-MM-DD format."
            );

            return;
        }

        if (editMode) {

            updateMarks(
                getValue(selectedRow, 0),
                student,
                subject,
                total,
                obtained,
                examDate
            );

        } else {

            insertMarks(
                student,
                subject,
                total,
                obtained,
                examDate
            );
        }
    }

    // FORM ROW

    private void addFormRow(
        JPanel form,
        String labelText,
        JComponent component
    ) {

        JLabel label = new JLabel(labelText);

        label.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        label.setForeground(TEXT);

        form.add(label);
        form.add(component);
    }

    // COMBO BOX STYLING

    private void styleComboBox(
        JComboBox<?> comboBox
    ) {

        comboBox.setBackground(PANEL_ALT);
        comboBox.setForeground(TEXT);

        comboBox.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );
    }

    // DARK DIALOG

    private int showDarkConfirmDialog(
        Component content,
        String title
    ) {

        UIManager.put("OptionPane.background", PANEL);
        UIManager.put("Panel.background", PANEL);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Button.background", PURPLE);
        UIManager.put("Button.foreground", Color.WHITE);

        return JOptionPane.showConfirmDialog(
            this,
            content,
            title,
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );
    }

    // LOAD STUDENTS

    private void loadStudents(
        JComboBox<StudentOption> studentBox
    ) {

        studentBox.removeAllItems();

        String sql =
            "SELECT student_id, registration_number, full_name " +
            "FROM students ORDER BY full_name";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return;
            }

            try (Statement statement =
                     connection.createStatement();

                 ResultSet result =
                     statement.executeQuery(sql)) {

                while (result.next()) {

                    studentBox.addItem(
                        new StudentOption(
                            result.getInt("student_id"),
                            result.getString("registration_number"),
                            result.getString("full_name")
                        )
                    );
                }
            }

        } catch (Exception e) {

            showError(
                "Unable to load students: " + e.getMessage()
            );
        }
    }

    // INSERT MARKS

    private void insertMarks(
        StudentOption student,
        String subject,
        double total,
        double obtained,
        Date examDate
    ) {

        String sql =
            "INSERT INTO marks " +
            "(student_id, subject_name, total_marks, obtained_marks, exam_date) " +
            "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {

                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                statement.setInt(1, student.id);
                statement.setString(2, subject);
                statement.setDouble(3, total);
                statement.setDouble(4, obtained);
                statement.setDate(5, examDate);

                statement.executeUpdate();

                JOptionPane.showMessageDialog(
                    this,
                    "Marks added successfully!\nPercentage: " +
                    String.format(
                        "%.2f%%",
                        obtained / total * 100
                    ) +
                    "\nGrade: " +
                    calculateGrade(obtained / total * 100),
                    "EduTrack",
                    JOptionPane.INFORMATION_MESSAGE
                );

                refreshData(
                    searchField.getText().trim()
                );
            }

        } catch (SQLException e) {

            showError(
                "Unable to add marks: " + e.getMessage()
            );
        }
    }

    // UPDATE MARKS

    private void updateMarks(
        String id,
        StudentOption student,
        String subject,
        double total,
        double obtained,
        Date examDate
    ) {

        String sql =
            "UPDATE marks SET student_id=?, subject_name=?, " +
            "total_marks=?, obtained_marks=?, exam_date=? " +
            "WHERE mark_id=?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {

                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                statement.setInt(1, student.id);
                statement.setString(2, subject);
                statement.setDouble(3, total);
                statement.setDouble(4, obtained);
                statement.setDate(5, examDate);
                statement.setInt(6, Integer.parseInt(id));

                statement.executeUpdate();

                JOptionPane.showMessageDialog(
                    this,
                    "Marks updated successfully!",
                    "EduTrack",
                    JOptionPane.INFORMATION_MESSAGE
                );

                refreshData(
                    searchField.getText().trim()
                );
            }

        } catch (SQLException e) {

            showError(
                "Unable to update marks: " + e.getMessage()
            );
        }
    }

    // DELETE MARKS

    private void deleteMarks() {

        int selectedRow = marksTable.getSelectedRow();

        if (selectedRow == -1) {

            showError(
                "Please select a marks record to delete."
            );

            return;
        }

        String id = getValue(selectedRow, 0);
        String subject = getValue(selectedRow, 3);

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete marks for " + subject + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
            "DELETE FROM marks WHERE mark_id=?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {

                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                statement.setInt(
                    1,
                    Integer.parseInt(id)
                );

                statement.executeUpdate();

                JOptionPane.showMessageDialog(
                    this,
                    "Marks deleted successfully!",
                    "EduTrack",
                    JOptionPane.INFORMATION_MESSAGE
                );

                refreshData(
                    searchField.getText().trim()
                );
            }

        } catch (SQLException e) {

            showError(
                "Unable to delete marks: " + e.getMessage()
            );
        }
    }

    // GRADE CALCULATION

    private String calculateGrade(double percentage) {

        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 50) return "D";
        if (percentage >= 40) return "E";

        return "F";
    }

    // GET TABLE VALUE

    private String getValue(
        int row,
        int column
    ) {

        Object value =
            marksTable.getValueAt(row, column);

        return value == null ? "" : value.toString();
    }

    // ERROR MESSAGE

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

    // STUDENT OPTION

    private static class StudentOption {

        int id;
        String registration;
        String name;

        StudentOption(
            int id,
            String registration,
            String name
        ) {

            this.id = id;
            this.registration = registration;
            this.name = name;
        }

        @Override
        public String toString() {

            return registration + " - " + name;
        }
    }

    // MAIN METHOD

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new MarksManagement().setVisible(true);
        });
    }
}
