
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.sql.*;

public class ReportsManagement extends JFrame {

    private final Color navy = new Color(22, 26, 55);
    private final Color purple = new Color(105, 76, 220);
    private final Color background = new Color(246, 247, 252);

    private JTable reportTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private JLabel studentsLabel;
    private JLabel attendanceLabel;
    private JLabel marksLabel;

    public ReportsManagement() {

        setTitle("EduTrack | Reports Management");
        setSize(1300, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        refreshReports("");
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(navy);
        header.setBorder(new EmptyBorder(22, 30, 22, 30));

        JLabel title = new JLabel("Reports Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
            "View academic performance and attendance reports"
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

        JPanel main = new JPanel(new BorderLayout(15, 18));
        main.setBackground(background);
        main.setBorder(new EmptyBorder(22, 28, 22, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel heading = new JLabel("Student Performance Reports");
        heading.setFont(new Font("SansSerif", Font.BOLD, 21));
        heading.setForeground(navy);

        JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 9, 0)
        );
        searchPanel.setOpaque(false);

        searchField = new JTextField(14);
        searchField.setPreferredSize(new Dimension(180, 38));

        JButton searchButton = createButton("Search", purple);
        JButton refreshButton = createButton(
            "Refresh", new Color(45, 145, 180)
        );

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
        reportTable.setRowHeight(38);
        reportTable.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        reportTable.setSelectionBackground(
            new Color(225, 218, 255)
        );

        reportTable.setSelectionForeground(navy);

        // Keep long student, department and course names readable.
        // A horizontal scrollbar appears when the full table is wider than the window.
        reportTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        reportTable.getTableHeader().setReorderingAllowed(false);

        int[] columnWidths = {
            100, 170, 240, 320, 320, 145, 160, 120
        };

        for (int i = 0; i < columnWidths.length; i++) {
            reportTable.getColumnModel()
                       .getColumn(i)
                       .setPreferredWidth(columnWidths[i]);
        }

        reportTable.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        reportTable.getTableHeader().setBackground(navy);
        reportTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(reportTable);
        scrollPane.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

        JPanel summary = new JPanel(
            new GridLayout(1, 3, 12, 0)
        );
        summary.setOpaque(false);

        studentsLabel = new JLabel("0");
        attendanceLabel = new JLabel("0%");
        marksLabel = new JLabel("0%");

        summary.add(createSummaryCard(
            "Total Students", studentsLabel
        ));

        summary.add(createSummaryCard(
            "Average Attendance", attendanceLabel
        ));

        summary.add(createSummaryCard(
            "Average Marks", marksLabel
        ));

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 12, 12)
        );
        buttons.setOpaque(false);

        JButton exportButton = createButton(
            "Export CSV", purple
        );

        JButton printButton = createButton(
            "Print Report", new Color(40, 150, 180)
        );

        exportButton.setPreferredSize(new Dimension(145, 42));
        printButton.setPreferredSize(new Dimension(145, 42));

        exportButton.addActionListener(e -> exportCSV());
        printButton.addActionListener(e -> printReport());

        buttons.add(exportButton);
        buttons.add(printButton);

        bottom.add(summary);
        bottom.add(buttons);

        main.add(top, BorderLayout.NORTH);
        main.add(scrollPane, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        return main;
    }

    private JPanel createSummaryCard(
        String title,
        JLabel value
    ) {

        JPanel card = new JPanel(new BorderLayout(5, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(12, 15, 12, 15));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.PLAIN, 12));
        heading.setForeground(new Color(115, 120, 140));

        value.setFont(new Font("SansSerif", Font.BOLD, 23));
        value.setForeground(navy);

        card.add(heading, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    private JButton createButton(
        String text,
        Color color
    ) {

        JButton button = new JButton(text);

        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 40));

        return button;
    }

    private void refreshReports(String keyword) {

        loadReports(keyword);
        loadSummary(keyword);
    }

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

            for (int column = 0;
                 column < tableModel.getColumnCount();
                 column++) {

                writer.write(
                    csvEscape(tableModel.getColumnName(column))
                );

                if (column < tableModel.getColumnCount() - 1) {
                    writer.write(",");
                }
            }

            writer.write("\n");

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
                file.getAbsolutePath()
            );

        } catch (Exception e) {

            showError(
                "Unable to export report: " + e.getMessage()
            );
        }
    }

    private String csvEscape(String value) {

        String escaped = value.replace("\"", "\"\"");

        return "\"" + escaped + "\"";
    }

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
                    "Report sent to printer successfully."
                );
            }

        } catch (Exception e) {

            showError(
                "Unable to print report: " + e.getMessage()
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

        SwingUtilities.invokeLater(() -> {
            new ReportsManagement().setVisible(true);
        });
    }
}
