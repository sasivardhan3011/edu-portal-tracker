import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;

/**
 * Individual student report window for EduTrack.
 * Uses the existing MySQL schema and DBConnection class.
 */
public class StudentIndividualReport extends JFrame {

    private final Color navy = new Color(22, 26, 55);
    private final Color purple = new Color(105, 76, 220);
    private final int studentId;
    private JEditorPane reportPane;
    private JPanel contentPanel;

    public StudentIndividualReport(int studentId) {
        this.studentId = studentId;

        setTitle("EduTrack | Individual Student Report");
        setSize(900, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createReportArea(), BorderLayout.CENTER);
        add(createActions(), BorderLayout.SOUTH);

        loadReport();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(navy);
        header.setBorder(new EmptyBorder(18, 25, 18, 25));

        JLabel title = new JLabel("Individual Student Report");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
            "Student profile, attendance and academic performance"
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(new Color(210, 215, 235));

        JPanel labels = new JPanel();
        labels.setOpaque(false);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        labels.add(title);
        labels.add(Box.createVerticalStrut(5));
        labels.add(subtitle);
        header.add(labels, BorderLayout.WEST);
        return header;
    }

    private JScrollPane createReportArea() {
        reportPane = new JEditorPane();
        reportPane.setContentType("text/html");
        reportPane.setEditable(false);
        reportPane.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        reportPane.setFont(new Font("SansSerif", Font.PLAIN, 13));
        reportPane.setBackground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(reportPane);
        scroll.setBorder(new EmptyBorder(18, 22, 18, 22));
        return scroll;
    }

    private JPanel createActions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        actions.setBackground(new Color(246, 247, 252));
        actions.setBorder(new EmptyBorder(4, 12, 4, 18));

        JButton print = new JButton("Print / Save as PDF");
        print.setFont(new Font("SansSerif", Font.BOLD, 13));
        print.setForeground(Color.WHITE);
        print.setBackground(purple);
        print.setFocusPainted(false);
        print.setBorderPainted(false);
        print.setPreferredSize(new Dimension(180, 42));
        print.addActionListener(e -> printReport());

        JButton close = new JButton("Close");
        close.setPreferredSize(new Dimension(100, 42));
        close.addActionListener(e -> dispose());

        actions.add(print);
        actions.add(close);
        return actions;
    }

    private void loadReport() {
        StringBuilder html = new StringBuilder();
        html.append("<html><body style='font-family:Arial,sans-serif;color:#161a37;padding:18px;'>");
        html.append("<h1 style='color:#694cdc;text-align:center;'>EduTrack</h1>");
        html.append("<h2 style='text-align:center;'>INDIVIDUAL STUDENT REPORT</h2>");
        html.append("<hr style='border:1px solid #694cdc;'>");

        String studentSql =
            "SELECT s.student_id, s.registration_number, s.full_name, s.email, " +
            "s.phone, s.gender, s.date_of_birth, s.admission_date, s.academic_year, s.status, " +
            "d.department_name, c.course_name " +
            "FROM students s " +
            "LEFT JOIN departments d ON s.department_id=d.department_id " +
            "LEFT JOIN courses c ON s.course_id=c.course_id " +
            "WHERE s.student_id=?";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                showError("Database connection failed.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(studentSql)) {
                ps.setInt(1, studentId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        showError("Student record was not found.");
                        dispose();
                        return;
                    }

                    html.append("<h3>Student Details</h3>");
                    html.append("<table width='100%' cellspacing='8'>");
                    addDetail(html, "Student ID", rs.getString("student_id"));
                    addDetail(html, "Registration Number", rs.getString("registration_number"));
                    addDetail(html, "Full Name", rs.getString("full_name"));
                    addDetail(html, "Email", rs.getString("email"));
                    addDetail(html, "Phone", rs.getString("phone"));
                    addDetail(html, "Gender", rs.getString("gender"));
                    addDetail(html, "Date of Birth", rs.getString("date_of_birth"));
                    addDetail(html, "Department", rs.getString("department_name"));
                    addDetail(html, "Course", rs.getString("course_name"));
                    addDetail(html, "Admission Date", rs.getString("admission_date"));
                    addDetail(html, "Academic Year", rs.getString("academic_year"));
                    addDetail(html, "Status", rs.getString("status"));
                    html.append("</table>");
                }
            }

            loadAttendance(con, html);
            loadMarks(con, html);

            html.append("<hr><p style='color:#777;text-align:center;font-size:10px;'>");
            html.append("Generated by EduTrack Student Management System</p>");
            html.append("</body></html>");
            reportPane.setText(html.toString());
            reportPane.setCaretPosition(0);

        } catch (Exception ex) {
            showError("Unable to generate student report: " + ex.getMessage());
        }
    }

    private void addDetail(StringBuilder html, String label, String value) {
        html.append("<tr><td style='width:34%;color:#666;'><b>")
            .append(escape(label))
            .append("</b></td><td>")
            .append(escape(value == null ? "Not available" : value))
            .append("</td></tr>");
    }

    private void loadAttendance(Connection con, StringBuilder html) throws SQLException {
        String sql =
            "SELECT COUNT(*) AS total, " +
            "SUM(CASE WHEN attendance_status='Present' THEN 1 ELSE 0 END) AS present_count, " +
            "SUM(CASE WHEN attendance_status='Absent' THEN 1 ELSE 0 END) AS absent_count, " +
            "SUM(CASE WHEN attendance_status='Late' THEN 1 ELSE 0 END) AS late_count " +
            "FROM attendance WHERE student_id=?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("total");
                    int present = rs.getInt("present_count");
                    int absent = rs.getInt("absent_count");
                    int late = rs.getInt("late_count");
                    double percentage = total == 0 ? 0.0 : present * 100.0 / total;

                    html.append("<h3>Attendance Summary</h3>");
                    html.append("<table width='100%' border='1' cellpadding='8' cellspacing='0' ")
                        .append("style='border-collapse:collapse;border-color:#ddd;'>");
                    html.append("<tr style='background:#eef0fa;'><th>Total Records</th><th>Present</th>")
                        .append("<th>Absent</th><th>Late</th><th>Attendance %</th></tr>");
                    html.append("<tr><td align='center'>").append(total)
                        .append("</td><td align='center'>").append(present)
                        .append("</td><td align='center'>").append(absent)
                        .append("</td><td align='center'>").append(late)
                        .append("</td><td align='center'>")
                        .append(String.format("%.2f%%", percentage))
                        .append("</td></tr></table>");
                }
            }
        }
    }

    private void loadMarks(Connection con, StringBuilder html) throws SQLException {
        String sql =
            "SELECT subject_name, total_marks, obtained_marks, exam_date " +
            "FROM marks WHERE student_id=? ORDER BY exam_date, subject_name";

        html.append("<h3>Subject-wise Examination Results</h3>");
        html.append("<table width='100%' border='1' cellpadding='8' cellspacing='0' ")
            .append("style='border-collapse:collapse;border-color:#ddd;'>");
        html.append("<tr style='background:#eef0fa;'><th>Subject</th><th>Total Marks</th>")
            .append("<th>Obtained Marks</th><th>Percentage</th><th>Grade</th><th>Exam Date</th></tr>");

        int count = 0;
        double totalPercentage = 0.0;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double total = rs.getDouble("total_marks");
                    double obtained = rs.getDouble("obtained_marks");
                    double percentage = total <= 0 ? 0.0 : obtained * 100.0 / total;
                    totalPercentage += percentage;
                    count++;

                    html.append("<tr><td>").append(escape(rs.getString("subject_name")))
                        .append("</td><td align='center'>").append(String.format("%.2f", total))
                        .append("</td><td align='center'>").append(String.format("%.2f", obtained))
                        .append("</td><td align='center'>").append(String.format("%.2f%%", percentage))
                        .append("</td><td align='center'>").append(gradeFor(percentage))
                        .append("</td><td align='center'>")
                        .append(escape(rs.getString("exam_date")))
                        .append("</td></tr>");
                }
            }
        }

        if (count == 0) {
            html.append("<tr><td colspan='6' align='center'>No examination records found.</td></tr>");
        }
        html.append("</table>");

        if (count > 0) {
            html.append("<p><b>Overall Average: </b>")
                .append(String.format("%.2f%%", totalPercentage / count))
                .append("</p>");
        }
    }

    private String gradeFor(double percentage) {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 50) return "D";
        return "F";
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    private void printReport() {
        try {
            boolean printed = reportPane.print(
                null, null, true, null, null, true
            );
            if (printed) {
                JOptionPane.showMessageDialog(
                    this,
                    "Report sent to the print dialog. To create a PDF, select Microsoft Print to PDF as the printer."
                );
            }
        } catch (Exception ex) {
            showError("Unable to print report: " + ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this, message, "EduTrack", JOptionPane.ERROR_MESSAGE
        );
    }
}
