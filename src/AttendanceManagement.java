import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class AttendanceManagement extends JFrame {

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

    private JTable attendanceTable;
    private DefaultTableModel tableModel;

    private JTextField searchField;
    private JTextField dateField;

    // Stores attendance changes until Save Attendance is clicked.
    private final Map<Integer, String> pendingChanges =
        new LinkedHashMap<>();

    private Date pendingDate;

    private JLabel totalLabel;
    private JLabel presentLabel;
    private JLabel absentLabel;
    private JLabel lateLabel;

    public AttendanceManagement() {

        setTitle("EduTrack | Attendance Management");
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

        JLabel title = new JLabel("Attendance Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Track student attendance and daily participation"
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

        // Heading and controls
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel heading = new JLabel("Daily Attendance");
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        heading.setForeground(TEXT);

        JPanel controls = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );
        controls.setOpaque(false);

        JLabel dateLabel = new JLabel("Date:");
        dateLabel.setForeground(TEXT);
        dateLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        dateField = new JTextField(LocalDate.now().toString(), 10);
        styleTextField(dateField);
        dateField.setPreferredSize(new Dimension(125, 40));

        searchField = new JTextField(12);
        styleTextField(searchField);
        searchField.setPreferredSize(new Dimension(150, 40));

        JButton dateButton = createButton("Load Date", GREEN);
        JButton searchButton = createButton("Search", PURPLE);
        JButton refreshButton = createButton("Refresh", BLUE);

        dateButton.addActionListener(e ->
            refreshData(searchField.getText().trim())
        );

        dateField.addActionListener(e ->
            refreshData(searchField.getText().trim())
        );

        searchButton.addActionListener(e ->
            refreshData(searchField.getText().trim())
        );

        searchField.addActionListener(e ->
            refreshData(searchField.getText().trim())
        );

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            dateField.setText(LocalDate.now().toString());
            refreshData("");
        });

        controls.add(dateLabel);
        controls.add(dateField);
        controls.add(dateButton);
        controls.add(searchField);
        controls.add(searchButton);
        controls.add(refreshButton);

        top.add(heading, BorderLayout.WEST);
        top.add(controls, BorderLayout.EAST);

        // Instruction
        JLabel instruction = new JLabel(
            "Click a student once to mark Present. Click again to mark Absent."
        );

        instruction.setFont(new Font("SansSerif", Font.PLAIN, 12));
        instruction.setForeground(MUTED);

        JPanel topContainer = new JPanel(new BorderLayout(5, 10));
        topContainer.setOpaque(false);
        topContainer.add(top, BorderLayout.NORTH);
        topContainer.add(instruction, BorderLayout.SOUTH);

        // Table
        String[] columns = {
            "Attendance ID",
            "Registration No.",
            "Student Name",
            "Attendance Date",
            "Status",
            "Student ID"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        attendanceTable = new JTable(tableModel);
        attendanceTable.setRowHeight(43);
        attendanceTable.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        attendanceTable.setForeground(TEXT);
        attendanceTable.setBackground(PANEL);
        attendanceTable.setSelectionBackground(PURPLE);
        attendanceTable.setSelectionForeground(Color.WHITE);
        attendanceTable.setGridColor(BORDER);
        attendanceTable.setShowGrid(true);
        attendanceTable.setIntercellSpacing(new Dimension(1, 1));

        attendanceTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        attendanceTable.setAutoResizeMode(
            JTable.AUTO_RESIZE_ALL_COLUMNS
        );

        attendanceTable.getTableHeader().setReorderingAllowed(false);

        int[] widths = {100, 190, 300, 160, 140};

        for (int i = 0; i < widths.length; i++) {

            attendanceTable.getColumnModel()
                           .getColumn(i)
                           .setPreferredWidth(widths[i]);
        }

        attendanceTable.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        attendanceTable.getTableHeader().setBackground(PANEL_ALT);
        attendanceTable.getTableHeader().setForeground(TEXT);

        attendanceTable.getTableHeader().setPreferredSize(
            new Dimension(0, 43)
        );

        // Status colors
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

                        if (column == 4 && value != null) {

                            String status = value.toString();

                            if (status.equals("Present")) {

                                component.setForeground(
                                    new Color(80, 220, 160)
                                );

                            } else if (status.equals("Absent")) {

                                component.setForeground(
                                    new Color(255, 105, 115)
                                );

                            } else if (status.equals("Late")) {

                                component.setForeground(
                                    new Color(255, 190, 85)
                                );

                            } else {

                                component.setForeground(MUTED);
                            }
                        }
                    }

                    setBorder(new EmptyBorder(0, 10, 0, 10));
                    return component;
                }
            };

        for (int i = 0; i < attendanceTable.getColumnCount(); i++) {

            attendanceTable.getColumnModel()
                           .getColumn(i)
                           .setCellRenderer(renderer);
        }

        // Keep student_id in the model for saving,
        // but do not display it in the table.
        attendanceTable.removeColumn(
            attendanceTable.getColumnModel().getColumn(5)
        );

        // Single click to toggle attendance without confirmation
        attendanceTable.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                if (e.getClickCount() == 1) {

                    int row = attendanceTable.rowAtPoint(e.getPoint());

                    if (row >= 0) {
                        toggleAttendance(row);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(attendanceTable);

        scrollPane.setBorder(
            BorderFactory.createLineBorder(BORDER)
        );

        scrollPane.getViewport().setBackground(PANEL);

        // Summary cards
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);

        bottom.setLayout(
            new BoxLayout(bottom, BoxLayout.Y_AXIS)
        );

        JPanel summary = new JPanel(
            new GridLayout(1, 4, 12, 0)
        );

        summary.setOpaque(false);

        totalLabel = createValueLabel();
        presentLabel = createValueLabel();
        absentLabel = createValueLabel();
        lateLabel = createValueLabel();

        summary.add(createSummaryCard(
            "Total Students", totalLabel, PURPLE
        ));

        summary.add(createSummaryCard(
            "Present", presentLabel, GREEN
        ));

        summary.add(createSummaryCard(
            "Absent", absentLabel, RED
        ));

        summary.add(createSummaryCard(
            "Late", lateLabel, ORANGE
        ));

        // Action buttons
        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 12, 12)
        );

        buttons.setOpaque(false);

        JButton markButton = createButton(
            "+ Mark Attendance", PURPLE
        );

        JButton editButton = createButton(
            "Edit Attendance", BLUE
        );

        JButton deleteButton = createButton(
            "Delete Record", RED
        );

        JButton saveButton = createButton(
            "Save Attendance", GREEN
        );

        markButton.setPreferredSize(new Dimension(180, 42));
        editButton.setPreferredSize(new Dimension(165, 42));
        deleteButton.setPreferredSize(new Dimension(155, 42));
        saveButton.setPreferredSize(new Dimension(175, 42));

        markButton.addActionListener(e ->
            openAttendanceForm(false)
        );

        editButton.addActionListener(e ->
            openAttendanceForm(true)
        );

        deleteButton.addActionListener(e ->
            deleteAttendance()
        );

        saveButton.addActionListener(e ->
            savePendingAttendance()
        );

        buttons.add(markButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(saveButton);

        bottom.add(summary);
        bottom.add(buttons);

        main.add(topContainer, BorderLayout.NORTH);
        main.add(scrollPane, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        return main;
    }

    // SUMMARY CARDS

    private JLabel createValueLabel() {

        JLabel label = new JLabel("0");
        label.setFont(new Font("SansSerif", Font.BOLD, 25));
        label.setForeground(TEXT);

        return label;
    }

    private JPanel createSummaryCard(
        String title,
        JLabel value,
        Color accent
    ) {

        JPanel card = new JPanel(new BorderLayout(5, 10));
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
        heading.setFont(new Font("SansSerif", Font.PLAIN, 12));
        heading.setForeground(MUTED);

        card.add(heading, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    // BUTTON STYLING

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(125, 40));

        return button;
    }

    // TEXT FIELD STYLING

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

    // DATE VALIDATION

    private Date getSelectedDate() {

        try {

            Date date = Date.valueOf(dateField.getText().trim());

            if (date.toLocalDate().isAfter(LocalDate.now())) {

                showError(
                    "Attendance date cannot be in the future."
                );

                return null;
            }

            return date;

        } catch (IllegalArgumentException e) {

            showError(
                "Enter a valid date in YYYY-MM-DD format."
            );

            return null;
        }
    }

    // REFRESH DATA

    private void refreshData(String keyword) {

        Date selectedDate = getSelectedDate();

        if (selectedDate == null) {
            return;
        }

        // Prevent losing unsaved changes when changing dates.
        if (!pendingChanges.isEmpty()
                && !selectedDate.equals(pendingDate)) {

            showError(
                "You have unsaved attendance changes for "
                + pendingDate
                + ". Please save them before switching dates."
            );

            dateField.setText(pendingDate.toString());
            return;
        }

        loadAttendance(keyword, selectedDate);
        loadSummary(selectedDate);
    }

    // LOAD ALL STUDENTS FOR THE SELECTED DATE

    private void loadAttendance(
        String keyword,
        Date selectedDate
    ) {

        tableModel.setRowCount(0);

        String sql =
            "SELECT a.attendance_id, s.registration_number, " +
            "s.full_name, ? AS attendance_date, " +
            "COALESCE(a.attendance_status, 'Not Marked') AS attendance_status, " +
            "s.student_id " +
            "FROM students s " +
            "LEFT JOIN attendance a " +
            "ON s.student_id = a.student_id " +
            "AND a.attendance_date = ? " +
            "WHERE s.registration_number LIKE ? " +
            "OR s.full_name LIKE ? " +
            "ORDER BY s.full_name";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {

                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                String search = "%" + keyword + "%";

                statement.setDate(1, selectedDate);
                statement.setDate(2, selectedDate);
                statement.setString(3, search);
                statement.setString(4, search);

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {

                        int studentId =
                            result.getInt("student_id");

                        String status =
                            result.getString("attendance_status");

                        // Show pending changes in the table.
                        if (pendingChanges.containsKey(studentId)) {

                            status = pendingChanges.get(studentId);
                        }

                        Object[] row = {

                            result.getObject("attendance_id"),
                            result.getString("registration_number"),
                            result.getString("full_name"),
                            result.getDate("attendance_date"),
                            status,
                            studentId
                        };

                        tableModel.addRow(row);
                    }
                }
            }

        } catch (Exception e) {

            showError(
                "Unable to load attendance: " + e.getMessage()
            );
        }
    }

    // DAILY SUMMARY

    private void loadSummary(Date selectedDate) {

        String sql =
            "SELECT s.student_id, " +
            "COALESCE(a.attendance_status, 'Not Marked') AS attendance_status " +
            "FROM students s " +
            "LEFT JOIN attendance a ON s.student_id = a.student_id " +
            "AND a.attendance_date = ?";

        int total = 0;
        int present = 0;
        int absent = 0;
        int late = 0;

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                statement.setDate(1, selectedDate);

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {

                        total++;

                        int studentId =
                            result.getInt("student_id");

                        String status =
                            result.getString("attendance_status");

                        // Include unsaved changes in summary cards.
                        if (pendingChanges.containsKey(studentId)) {

                            status = pendingChanges.get(studentId);
                        }

                        if ("Present".equals(status)) {
                            present++;
                        } else if ("Absent".equals(status)) {
                            absent++;
                        } else if ("Late".equals(status)) {
                            late++;
                        }
                    }
                }
            }

            totalLabel.setText(String.valueOf(total));
            presentLabel.setText(String.valueOf(present));
            absentLabel.setText(String.valueOf(absent));
            lateLabel.setText(String.valueOf(late));

        } catch (Exception e) {

            showError(
                "Unable to load attendance summary: " + e.getMessage()
            );
        }
    }

    // CLICK TO TOGGLE PRESENT / ABSENT

    private void toggleAttendance(int row) {

        Date selectedDate = getSelectedDate();

        if (selectedDate == null) {
            return;
        }

        if (!pendingChanges.isEmpty()
                && !selectedDate.equals(pendingDate)) {

            showError(
                "Please save pending changes before changing the date."
            );

            dateField.setText(pendingDate.toString());
            return;
        }

        int modelRow =
            attendanceTable.convertRowIndexToModel(row);

        int studentId = Integer.parseInt(
            tableModel.getValueAt(modelRow, 5).toString()
        );

        String currentStatus = getValue(modelRow, 4);

        String newStatus =
            "Present".equals(currentStatus)
                ? "Absent"
                : "Present";

        if (pendingChanges.isEmpty()) {
            pendingDate = selectedDate;
        }

        // Store change in memory, not in MySQL yet.
        pendingChanges.put(studentId, newStatus);

        // Update table immediately.
        tableModel.setValueAt(newStatus, modelRow, 4);

        // Update summary immediately.
        loadSummary(selectedDate);
    }

    // SAVE ALL CHANGED STUDENT STATUSES TOGETHER

    private void savePendingAttendance() {

        if (pendingChanges.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "There are no attendance changes to save.",
                "EduTrack",
                JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        String sql =
            "INSERT INTO attendance " +
            "(student_id, attendance_date, attendance_status) " +
            "VALUES (?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE " +
            "attendance_status = VALUES(attendance_status)";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {

                showError("Database connection failed.");
                return;
            }

            connection.setAutoCommit(false);

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                for (Map.Entry<Integer, String> entry :
                        pendingChanges.entrySet()) {

                    statement.setInt(1, entry.getKey());
                    statement.setDate(2, pendingDate);
                    statement.setString(3, entry.getValue());

                    statement.addBatch();
                }

                // Save all records together.
                statement.executeBatch();

                connection.commit();

            } catch (SQLException e) {

                connection.rollback();
                throw e;

            } finally {

                connection.setAutoCommit(true);
            }

            // Clear pending changes only after successful saving.
            pendingChanges.clear();
            pendingDate = null;

            refreshData(searchField.getText().trim());

            JOptionPane.showMessageDialog(
                this,
                "Attendance saved successfully!",
                "EduTrack",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException e) {

            showError(
                "Unable to save attendance: " + e.getMessage()
            );
        }
    }

    // ADD / EDIT ATTENDANCE FORM

    private void openAttendanceForm(boolean editMode) {

        if (!pendingChanges.isEmpty()) {

            showError(
                "Please save pending attendance changes before using Add/Edit."
            );

            return;
        }

        int selectedRow = attendanceTable.getSelectedRow();

        if (editMode && selectedRow == -1) {

            showError(
                "Please select an attendance record to edit."
            );

            return;
        }

        if (editMode &&
            getValue(selectedRow, 4).equals("Not Marked")) {

            showError(
                "This student has no attendance record to edit. " +
                "Click the student row to mark attendance first."
            );

            return;
        }

        JComboBox<StudentOption> studentBox =
            new JComboBox<>();

        JTextField dateInput = new JTextField(
            dateField.getText().trim()
        );

        JComboBox<String> statusBox =
            new JComboBox<>(
                new String[]{"Present", "Absent", "Late"}
            );

        loadStudents(studentBox);

        if (studentBox.getItemCount() == 0) {

            showError(
                "No students found. Please add a student first."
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

            dateInput.setText(getValue(selectedRow, 3));

            statusBox.setSelectedItem(
                getValue(selectedRow, 4)
            );
        }

        styleTextField(dateInput);

        statusBox.setBackground(PANEL_ALT);
        statusBox.setForeground(TEXT);

        JPanel form = new JPanel(
            new GridLayout(3, 2, 12, 15)
        );

        form.setBackground(PANEL);
        form.setBorder(
            new EmptyBorder(20, 20, 20, 20)
        );

        addFormRow(form, "Select Student", studentBox);

        addFormRow(
            form,
            "Attendance Date (YYYY-MM-DD)",
            dateInput
        );

        addFormRow(
            form,
            "Attendance Status",
            statusBox
        );

        String title = editMode
            ? "Edit Attendance"
            : "Mark Attendance";

        int option = showDarkConfirmDialog(form, title);

        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        StudentOption student =
            (StudentOption) studentBox.getSelectedItem();

        if (student == null) {

            showError("Please select a student.");
            return;
        }

        Date attendanceDate;

        try {

            attendanceDate = Date.valueOf(
                dateInput.getText().trim()
            );

            if (attendanceDate.toLocalDate()
                    .isAfter(LocalDate.now())) {

                showError(
                    "Attendance date cannot be in the future."
                );

                return;
            }

        } catch (IllegalArgumentException e) {

            showError(
                "Enter a valid date in YYYY-MM-DD format."
            );

            return;
        }

        String status =
            (String) statusBox.getSelectedItem();

        saveAttendance(student, attendanceDate, status);
    }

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

    // SAVE INDIVIDUAL ATTENDANCE RECORD

    private void saveAttendance(
        StudentOption student,
        Date attendanceDate,
        String status
    ) {

        String sql =
            "INSERT INTO attendance " +
            "(student_id, attendance_date, attendance_status) " +
            "VALUES (?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE " +
            "attendance_status = VALUES(attendance_status)";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {

                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                statement.setInt(1, student.id);
                statement.setDate(2, attendanceDate);
                statement.setString(3, status);

                statement.executeUpdate();

                JOptionPane.showMessageDialog(
                    this,
                    "Attendance saved successfully!",
                    "EduTrack",
                    JOptionPane.INFORMATION_MESSAGE
                );

                dateField.setText(attendanceDate.toString());

                refreshData(
                    searchField.getText().trim()
                );
            }

        } catch (SQLException e) {

            showError(
                "Unable to save attendance: " + e.getMessage()
            );
        }
    }

    // DELETE ATTENDANCE

    private void deleteAttendance() {

        if (!pendingChanges.isEmpty()) {

            showError(
                "Please save pending attendance changes before deleting a record."
            );

            return;
        }

        int selectedRow = attendanceTable.getSelectedRow();

        if (selectedRow == -1) {

            showError(
                "Please select an attendance record to delete."
            );

            return;
        }

        String id = getValue(selectedRow, 0);

        if (id.isEmpty() || id.equals("null")) {

            showError(
                "This student has no attendance record to delete."
            );

            return;
        }

        String studentName =
            getValue(selectedRow, 2);

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete attendance record for " + studentName + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
            "DELETE FROM attendance WHERE attendance_id = ?";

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
                    "Attendance record deleted successfully!",
                    "EduTrack",
                    JOptionPane.INFORMATION_MESSAGE
                );

                refreshData(
                    searchField.getText().trim()
                );
            }

        } catch (SQLException e) {

            showError(
                "Unable to delete attendance: " + e.getMessage()
            );
        }
    }

    // HELPER METHODS

    private String getValue(int row, int column) {

        Object value =
            attendanceTable.getValueAt(row, column);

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
            new AttendanceManagement().setVisible(true);
        });
    }
}