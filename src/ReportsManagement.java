
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.sql.*;

public class ReportsManagement extends JFrame {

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
    private final Color ORANGE = new Color(232, 153, 43);
    private final Color BORDER = new Color(58, 63, 91);

    private JTable reportTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private JLabel studentsLabel;
    private JLabel attendanceLabel;
    private JLabel marksLabel;

    public ReportsManagement() {

        setTitle("EduTrack | Reports Management");
        setSize(1350, 800);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);

        add(createHeader(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        refreshReports("");
    }

    // HEADER

    private JPanel createHeader() {

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(SIDEBAR);
        header.setBorder(new EmptyBorder(24, 30, 24, 30));

        JLabel title = new JLabel("Reports Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "View academic performance and attendance reports"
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

        // Heading and search
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel heading = new JLabel("Student Performance Reports");
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        heading.setForeground(TEXT);

        JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 9, 0)
        );
        searchPanel.setOpaque(false);

        searchField = new JTextField(14);
        styleTextField(searchField);
        searchField.setPreferredSize(new Dimension(190, 40));

        JButton searchButton = createButton("Search", PURPLE);
        JButton refreshButton = createButton("Refresh", BLUE);

        searchButton.addActionListener(e ->
            refreshReports(searchField.getText().trim())
        );

        searchField.addActionListener(e ->
            refreshReports(searchField.getText().trim())
        );

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            refreshReports("");
        });

        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        top.add(heading, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);

        // Table
        String[] columns = {
            "Student ID",
            "Registration No.",
            "Student Name",
            "Department",
            "Course",
            "Attendance %",
            "Average Marks %",
            "Exam Count"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reportTable = new JTable(tableModel);

        reportTable.setRowHeight(43);
        reportTable.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        reportTable.setForeground(TEXT);
        reportTable.setBackground(PANEL);
        reportTable.setSelectionBackground(PURPLE);
        reportTable.setSelectionForeground(Color.WHITE);
        reportTable.setGridColor(BORDER);
        reportTable.setShowGrid(true);
        reportTable.setIntercellSpacing(new Dimension(1, 1));

        reportTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        // Keep long names readable with horizontal scrolling.
        reportTable.setAutoResizeMode(
            JTable.AUTO_RESIZE_OFF
        );

        reportTable.getTableHeader().setReorderingAllowed(false);

        int[] columnWidths = {
            100,  // Student ID
            190,  // Registration No.
            280,  // Student Name
            300,  // Department
            300,  // Course
            150,  // Attendance %
            170,  // Average Marks %
            120   // Exam Count
        };

        for (int i = 0; i < columnWidths.length; i++) {

            reportTable.getColumnModel()
                       .getColumn(i)
                       .setPreferredWidth(columnWidths[i]);
        }

        // Table header
        reportTable.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        reportTable.getTableHeader().setBackground(PANEL_ALT);
        reportTable.getTableHeader().setForeground(TEXT);

        reportTable.getTableHeader().setPreferredSize(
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

                        // Highlight performance percentages.
                        if ((column == 5 || column == 6)
                                && value != null) {

                            try {

                                double percentage = Double.parseDouble(
                                    value.toString().replace("%", "")
                                );

                                if (percentage >= 80) {

                                    component.setForeground(
                                        new Color(80, 220, 160)
                                    );

                                } else if (percentage >= 50) {

                                    component.setForeground(
                                        new Color(255, 190, 85)
                                    );

                                } else {

                                    component.setForeground(
                                        new Color(255, 105, 115)
                                    );
                                }

                            } catch (NumberFormatException ignored) {
                                component.setForeground(TEXT);
                            }
                        }
                    }

                    setBorder(
                        new EmptyBorder(0, 10, 0, 10)
                    );

                    return component;
                }
            };

        for (int i = 0; i < reportTable.getColumnCount(); i++) {

            reportTable.getColumnModel()
                       .getColumn(i)
                       .setCellRenderer(renderer);
        }

        // Scroll pane
        JScrollPane scrollPane = new JScrollPane(reportTable);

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

        studentsLabel = createValueLabel();
        attendanceLabel = createValueLabel();
        marksLabel = createValueLabel();

        summary.add(createSummaryCard(
            "Total Students", studentsLabel, PURPLE
        ));

        summary.add(createSummaryCard(
            "Average Attendance", attendanceLabel, BLUE
        ));

        summary.add(createSummaryCard(
            "Average Marks", marksLabel, GREEN
        ));

        // Action buttons
        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 12, 12)
        );
        buttons.setOpaque(false);

        JButton exportButton = createButton(
            "Export CSV", PURPLE
        );

        JButton printButton = createButton(
            "Print Report", BLUE
        );

        JButton individualButton = createButton(
            "Student Report", GREEN
        );

        exportButton.setPreferredSize(new Dimension(155, 42));
        printButton.setPreferredSize(new Dimension(155, 42));
        individualButton.setPreferredSize(new Dimension(165, 42));

        exportButton.addActionListener(e -> exportCSV());
        printButton.addActionListener(e -> printReport());
        individualButton.addActionListener(e -> openIndividualReport());

        buttons.add(exportButton);
        buttons.add(printButton);
        buttons.add(individualButton);

        bottom.add(summary);
        bottom.add(buttons);

        main.add(top, BorderLayout.NORTH);
        main.add(scrollPane, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        return main;
    }

    // SUMMARY VALUE LABEL

    private JLabel createValueLabel() {

        JLabel label = new JLabel("0");

        label.setFont(
            new Font("SansSerif", Font.BOLD, 25)
        );

        label.setForeground(TEXT);

        return label;
    }

    // SUMMARY CARD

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

    // REFRESH REPORTS

    private void refreshReports(String keyword) {

        loadReports(keyword);
        loadSummary(keyword);
    }

    // REPORT SQL

    private String getReportSQL() {

        return
            "SELECT s.student_id, s.registration_number, s.full_name, " +
            "COALESCE(d.department_name, 'Not Assigned') AS department_name, " +
            "COALESCE(c.course_name, 'Not Assigned') AS course_name, " +

            "COALESCE(a.total_attendance, 0) AS total_attendance, " +
            "COALESCE(a.present_count, 0) AS present_count, " +

            "CASE WHEN COALESCE(a.total_attendance, 0) = 0 THEN 0 " +
            "ELSE a.present_count * 100.0 / a.total_attendance END " +
            "AS attendance_percentage, " +

            "COALESCE(m.average_percentage, 0) AS average_percentage, " +
            "COALESCE(m.exam_count, 0) AS exam_count " +

            "FROM students s " +

            "LEFT JOIN departments d " +
            "ON s.department_id = d.department_id " +

            "LEFT JOIN courses c " +
            "ON s.course_id = c.course_id " +

            "LEFT JOIN (" +
            "SELECT student_id, COUNT(*) AS total_attendance, " +
            "SUM(CASE WHEN attendance_status='Present' THEN 1 ELSE 0 END) " +
            "AS present_count " +
            "FROM attendance GROUP BY student_id" +
            ") a ON s.student_id = a.student_id " +

            "LEFT JOIN (" +
            "SELECT student_id, COUNT(*) AS exam_count, " +
            "AVG(obtained_marks * 100.0 / NULLIF(total_marks, 0)) " +
            "AS average_percentage " +
            "FROM marks WHERE total_marks > 0 GROUP BY student_id" +
            ") m ON s.student_id = m.student_id " +

            "WHERE s.registration_number LIKE ? " +
            "OR s.full_name LIKE ? " +
            "OR d.department_name LIKE ? " +
            "OR c.course_name LIKE ? " +

            "ORDER BY s.student_id";
    }

    // LOAD REPORTS

    private void loadReports(String keyword) {

        tableModel.setRowCount(0);

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {

                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(getReportSQL())) {

                String search = "%" + keyword + "%";

                for (int i = 1; i <= 4; i++) {
                    statement.setString(i, search);
                }

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {

                        Object[] row = {

                            result.getInt("student_id"),

                            result.getString("registration_number"),

                            result.getString("full_name"),

                            result.getString("department_name"),

                            result.getString("course_name"),

                            String.format(
                                "%.2f%%",
                                result.getDouble("attendance_percentage")
                            ),

                            String.format(
                                "%.2f%%",
                                result.getDouble("average_percentage")
                            ),

                            result.getInt("exam_count")
                        };

                        tableModel.addRow(row);
                    }
                }
            }

        } catch (Exception e) {

            showError(
                "Unable to load reports: " + e.getMessage()
            );
        }
    }

    // LOAD SUMMARY

    private void loadSummary(String keyword) {

        String sql =
            "SELECT COUNT(*) AS total_students, " +
            "COALESCE(AVG(attendance_percentage), 0) AS avg_attendance, " +
            "COALESCE(AVG(average_percentage), 0) AS avg_marks " +
            "FROM (" + getReportSQL() + ") report_data";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                String search = "%" + keyword + "%";

                for (int i = 1; i <= 4; i++) {
                    statement.setString(i, search);
                }

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                        studentsLabel.setText(
                            String.valueOf(
                                result.getInt("total_students")
                            )
                        );

                        attendanceLabel.setText(
                            String.format(
                                "%.2f%%",
                                result.getDouble("avg_attendance")
                            )
                        );

                        marksLabel.setText(
                            String.format(
                                "%.2f%%",
                                result.getDouble("avg_marks")
                            )
                        );
                    }
                }
            }

        } catch (Exception e) {

            showError(
                "Unable to calculate report summary: " + e.getMessage()
            );
        }
    }

    // EXPORT CSV

    private void exportCSV() {

        if (tableModel.getRowCount() == 0) {

            showError("There are no records to export.");
            return;
        }

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Save EduTrack Report");

        chooser.setSelectedFile(
            new File("EduTrack_Student_Report.csv")
        );

        int choice = chooser.showSaveDialog(this);

        if (choice != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".csv")) {

            file = new File(file.getAbsolutePath() + ".csv");
        }

        try (FileWriter writer = new FileWriter(file)) {

            // CSV headers
            for (int column = 0;
                 column < tableModel.getColumnCount();
                 column++) {

                writer.write(
                    csvEscape(
                        tableModel.getColumnName(column)
                    )
                );

                if (column < tableModel.getColumnCount() - 1) {
                    writer.write(",");
                }
            }

            writer.write("\n");

            // CSV data
            for (int row = 0;
                 row < tableModel.getRowCount();
                 row++) {

                for (int column = 0;
                     column < tableModel.getColumnCount();
                     column++) {

                    Object value =
                        tableModel.getValueAt(row, column);

                    writer.write(
                        csvEscape(
                            value == null ? "" : value.toString()
                        )
                    );

                    if (column < tableModel.getColumnCount() - 1) {
                        writer.write(",");
                    }
                }

                writer.write("\n");
            }

            JOptionPane.showMessageDialog(
                this,
                "Report exported successfully!\n" +
                file.getAbsolutePath(),
                "EduTrack",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception e) {

            showError(
                "Unable to export report: " + e.getMessage()
            );
        }
    }

    // CSV ESCAPING

    private String csvEscape(String value) {

        String escaped = value.replace("\"", "\"\"");

        return "\"" + escaped + "\"";
    }

    // OPEN INDIVIDUAL STUDENT REPORT

    private void openIndividualReport() {

        int selectedRow = reportTable.getSelectedRow();

        if (selectedRow < 0) {

            showError(
                "Please select a student from the report table first."
            );

            return;
        }

        int modelRow =
            reportTable.convertRowIndexToModel(selectedRow);

        int studentId = Integer.parseInt(
            tableModel.getValueAt(modelRow, 0).toString()
        );

        new StudentIndividualReport(studentId).setVisible(true);
    }

    // PRINT REPORT

    private void printReport() {

        try {

            boolean complete = reportTable.print(
                JTable.PrintMode.FIT_WIDTH,
                null,
                null
            );

            if (complete) {

                JOptionPane.showMessageDialog(
                    this,
                    "Report sent to printer successfully.",
                    "EduTrack",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (Exception e) {

            showError(
                "Unable to print report: " + e.getMessage()
            );
        }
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

    // MAIN METHOD

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new ReportsManagement().setVisible(true);
        });
    }
}
