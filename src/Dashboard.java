
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.*;
import java.sql.*;

public class Dashboard extends JFrame {

    private final Color BG = EduTrackTheme.BG;
    private final Color SIDEBAR = EduTrackTheme.SIDEBAR;
    private final Color PANEL = EduTrackTheme.PANEL;
    private final Color TEXT = EduTrackTheme.TEXT;
    private final Color MUTED = EduTrackTheme.MUTED;
    private final Color PURPLE = EduTrackTheme.PURPLE;
    private final Color BLUE = EduTrackTheme.BLUE;
    private final Color ORANGE = EduTrackTheme.ORANGE;
    private final Color RED = EduTrackTheme.RED;

    private JLabel studentsValue;
    private JLabel coursesValue;
    private JLabel departmentsValue;
    private JLabel attendanceValue;

    private JTable recentTable;
    private DefaultTableModel tableModel;

    private BarChart attendanceChart;

    // All management modules are displayed inside this single Dashboard window.
    private CardLayout moduleLayout;
    private JPanel moduleCards;
    private JButton activeMenuButton;
    private final java.util.Map<String, JFrame> moduleFrames = new java.util.HashMap<>();
    private final java.util.Map<String, Component> moduleComponents = new java.util.HashMap<>();

    public Dashboard(String adminName) {

        setTitle("EduTrack | Admin Dashboard");
        setSize(1350, 820);
        setMinimumSize(new Dimension(1050, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);

        add(createSidebar(), BorderLayout.WEST);

        moduleLayout = new CardLayout();
        moduleCards = new JPanel(moduleLayout);
        moduleCards.setBackground(BG);
        moduleCards.add(createMainContent(adminName), "home");
        add(moduleCards, BorderLayout.CENTER);
        moduleLayout.show(moduleCards, "home");

        loadStatistics();
        loadRecentStudents();
    }

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR);
        sidebar.setPreferredSize(new Dimension(235, 800));
        sidebar.setBorder(new EmptyBorder(28, 17, 22, 17));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("✦  EduTrack");
        logo.setFont(new Font("SansSerif", Font.BOLD, 27));
        logo.setForeground(Color.WHITE);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(65));

        JLabel menuTitle = new JLabel("MAIN MENU");
        menuTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        menuTitle.setForeground(MUTED);

        sidebar.add(menuTitle);
        sidebar.add(Box.createVerticalStrut(18));

        addMenuItem(sidebar, "▦   Dashboard", true);
        addMenuItem(sidebar, "♙   Students", false);
        addMenuItem(sidebar, "▤   Courses", false);
        addMenuItem(sidebar, "▥   Departments", false);
        addMenuItem(sidebar, "✓   Attendance", false);
        addMenuItem(sidebar, "▧   Marks", false);
        addMenuItem(sidebar, "▤   Reports", false);

        sidebar.add(Box.createVerticalGlue());

        JLabel version = new JLabel("EduTrack v2.0");
        version.setForeground(MUTED);
        version.setFont(new Font("SansSerif", Font.PLAIN, 12));

        sidebar.add(version);

        return sidebar;
    }

    private void addMenuItem(
        JPanel sidebar,
        String name,
        boolean active
    ) {

        JButton button = new JButton(name);

        button.setFont(new Font("SansSerif", Font.PLAIN, 14));
        button.setForeground(Color.WHITE);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(205, 48));
        button.setPreferredSize(new Dimension(205, 48));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(0, 14, 0, 0));
        button.setBackground(active ? PURPLE : SIDEBAR);
        if (active) {
            activeMenuButton = button;
        }

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (button != activeMenuButton) {
                    button.setBackground(new Color(39, 42, 67));
                }
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                if (button != activeMenuButton) {
                    button.setBackground(SIDEBAR);
                }
            }
        });

        button.addActionListener(e -> {
            setActiveMenuItem(button);

            if (name.contains("Dashboard")) {
                moduleLayout.show(moduleCards, "home");
                loadStatistics();
                loadRecentStudents();

            } else if (name.contains("Students")) {
                showModule("students", new StudentManagement());

            } else if (name.contains("Courses")) {
                showModule("courses", new CoursesManagement());

            } else if (name.contains("Departments")) {
                showModule("departments", new DepartmentManagement());

            } else if (name.contains("Attendance")) {
                showModule("attendance", new AttendanceManagement());

            } else if (name.contains("Marks")) {
                showModule("marks", new MarksManagement());

            } else if (name.contains("Reports")) {
                showModule("reports", new ReportsManagement());
            }
        });

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(8));
    }

    // Keeps the selected sidebar item highlighted while navigating between modules.
    private void setActiveMenuItem(JButton selectedButton) {
        if (activeMenuButton != null && activeMenuButton != selectedButton) {
            activeMenuButton.setBackground(SIDEBAR);
        }
        activeMenuButton = selectedButton;
        activeMenuButton.setBackground(PURPLE);
    }

    /**
     * Embeds an existing management screen's content pane inside the Dashboard.
     * The module JFrame is kept hidden as a dialog owner so existing JOptionPane
     * and form dialogs continue to work without opening a separate module window.
     */
    private void showModule(String key, JFrame moduleFrame) {
        try {
            JFrame previous = moduleFrames.put(key, moduleFrame);
            Component previousContent = moduleComponents.remove(key);
            if (previousContent != null) {
                moduleCards.remove(previousContent);
            }
            if (previous != null) {
                previous.dispose();
            }

            moduleFrame.setVisible(false);
            Container moduleContent = moduleFrame.getContentPane();
            moduleFrame.setContentPane(new JPanel());

            moduleContent.setPreferredSize(null);
            moduleComponents.put(key, moduleContent);
            moduleCards.add(moduleContent, key);
            moduleCards.revalidate();
            moduleCards.repaint();
            moduleLayout.show(moduleCards, key);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to open this section: " + ex.getMessage(),
                "EduTrack",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private JPanel createMainContent(String adminName) {

        JPanel main = new JPanel(new BorderLayout(0, 24));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(28, 32, 28, 32));

        // HEADER

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 31));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Welcome back, " + adminName
            + "! Here's your academic overview."
        );

        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(MUTED);

        heading.add(title);
        heading.add(Box.createVerticalStrut(7));
        heading.add(subtitle);

        JButton refresh = createButton("↻  Refresh", PURPLE);

        refresh.addActionListener(e -> {
            loadStatistics();
            loadRecentStudents();
        });

        header.add(heading, BorderLayout.WEST);
        header.add(refresh, BorderLayout.EAST);

        // MAIN DASHBOARD CONTENT

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        // STATISTICS CARDS

        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 15));
        cards.setOpaque(false);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 145));

        studentsValue = new JLabel("0");
        coursesValue = new JLabel("0");
        departmentsValue = new JLabel("0");
        attendanceValue = new JLabel("0");

        cards.add(createStatCard(
            "TOTAL STUDENTS", studentsValue, "♙", PURPLE
        ));

        cards.add(createStatCard(
            "TOTAL COURSES", coursesValue, "▤", ORANGE
        ));

        cards.add(createStatCard(
            "DEPARTMENTS", departmentsValue, "▥", BLUE
        ));

        cards.add(createStatCard(
            "ATTENDANCE RECORDS", attendanceValue, "✓", RED
        ));

        content.add(cards);
        content.add(Box.createVerticalStrut(22));

        // CHARTS SECTION

        JPanel charts = new JPanel(new GridLayout(1, 2, 18, 18));
        charts.setOpaque(false);
        charts.setMaximumSize(new Dimension(Integer.MAX_VALUE, 275));

        attendanceChart = new BarChart();

        charts.add(createChartPanel(
            "Attendance Overview",
            attendanceChart
        ));

        charts.add(createPerformancePanel());

        content.add(charts);
        content.add(Box.createVerticalStrut(22));

        // RECENT STUDENTS SECTION

        JPanel recentPanel = new JPanel(new BorderLayout(0, 15));
        recentPanel.setBackground(PANEL);
        recentPanel.setBorder(new EmptyBorder(18, 20, 18, 20));
        recentPanel.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 250)
        );

        JLabel recentTitle = new JLabel("Recent Students");
        recentTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        recentTitle.setForeground(TEXT);

        String[] columns = {
            "Registration Number",
            "Student Name",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        recentTable = new JTable(tableModel);
        styleTable(recentTable);

        JScrollPane scroll = new JScrollPane(recentTable);
        scroll.setBorder(
            new LineBorder(new Color(57, 62, 88), 1)
        );
        scroll.getViewport().setBackground(PANEL);

        recentPanel.add(recentTitle, BorderLayout.NORTH);
        recentPanel.add(scroll, BorderLayout.CENTER);

        content.add(recentPanel);

        JScrollPane contentScroll = new JScrollPane(content);
        contentScroll.setBorder(null);
        contentScroll.setOpaque(false);
        contentScroll.getViewport().setOpaque(false);
        contentScroll.getVerticalScrollBar().setUnitIncrement(16);

        main.add(header, BorderLayout.NORTH);
        main.add(contentScroll, BorderLayout.CENTER);

        return main;
    }

    private JPanel createStatCard(
        String title,
        JLabel value,
        String symbol,
        Color accent
    ) {

        JPanel card = new JPanel(new BorderLayout(8, 12));
        card.setBackground(accent);
        card.setBorder(new EmptyBorder(18, 17, 17, 17));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 11));
        heading.setForeground(Color.WHITE);

        value.setFont(new Font("SansSerif", Font.BOLD, 32));
        value.setForeground(Color.WHITE);

        JLabel icon = new JLabel(symbol);
        icon.setFont(new Font("SansSerif", Font.BOLD, 29));
        icon.setForeground(Color.WHITE);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(value, BorderLayout.WEST);
        bottom.add(icon, BorderLayout.EAST);

        card.add(heading, BorderLayout.NORTH);
        card.add(bottom, BorderLayout.CENTER);

        return card;
    }

    private JPanel createChartPanel(
        String title,
        JComponent chart
    ) {

        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(PANEL);
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 17));
        heading.setForeground(TEXT);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(chart, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createPerformancePanel() {

        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(PANEL);
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel heading = new JLabel("Academic Overview");
        heading.setFont(new Font("SansSerif", Font.BOLD, 17));
        heading.setForeground(TEXT);

        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));

        addOverviewItem(
            details, "Student Records",
            "Connected to MySQL", PURPLE
        );

        addOverviewItem(
            details, "Course Management",
            "Courses and departments", BLUE
        );

        addOverviewItem(
            details, "Attendance Tracking",
            "Present, Absent and Late", ORANGE
        );

        addOverviewItem(
            details, "Examination Results",
            "Marks and grades", RED
        );

        panel.add(heading, BorderLayout.NORTH);
        panel.add(details, BorderLayout.CENTER);

        return panel;
    }

    private void addOverviewItem(
        JPanel parent,
        String title,
        String description,
        Color accent
    ) {

        JPanel item = new JPanel(new BorderLayout(12, 3));
        item.setOpaque(false);
        item.setBorder(new EmptyBorder(8, 0, 8, 0));

        JPanel marker = new JPanel();
        marker.setBackground(accent);
        marker.setPreferredSize(new Dimension(5, 35));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        JLabel name = new JLabel(title);
        name.setForeground(TEXT);
        name.setFont(new Font("SansSerif", Font.BOLD, 13));

        JLabel desc = new JLabel(description);
        desc.setForeground(MUTED);
        desc.setFont(new Font("SansSerif", Font.PLAIN, 11));

        text.add(name);
        text.add(Box.createVerticalStrut(4));
        text.add(desc);

        item.add(marker, BorderLayout.WEST);
        item.add(text, BorderLayout.CENTER);

        parent.add(item);
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(125, 43));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void styleTable(JTable table) {

        table.setBackground(PANEL);
        table.setForeground(TEXT);
        table.setGridColor(new Color(57, 62, 88));
        table.setSelectionBackground(new Color(78, 67, 145));
        table.setSelectionForeground(Color.WHITE);
        table.setRowHeight(32);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(24, 27, 47));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(0, 35));
    }

    private void loadStatistics() {

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return;
            }

            try (Statement statement = connection.createStatement()) {

                updateCount(
                    statement,
                    "SELECT COUNT(*) FROM students",
                    studentsValue
                );

                updateCount(
                    statement,
                    "SELECT COUNT(*) FROM courses",
                    coursesValue
                );

                updateCount(
                    statement,
                    "SELECT COUNT(*) FROM departments",
                    departmentsValue
                );

                updateCount(
                    statement,
                    "SELECT COUNT(*) FROM attendance",
                    attendanceValue
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to load dashboard statistics.\n"
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void updateCount(
        Statement statement,
        String sql,
        JLabel label
    ) throws Exception {

        try (ResultSet result = statement.executeQuery(sql)) {

            if (result.next()) {
                label.setText(result.getString(1));
            }
        }
    }

    private void loadRecentStudents() {

        if (tableModel == null) {
            return;
        }

        tableModel.setRowCount(0);

        String sql =
            "SELECT registration_number, full_name, status "
            + "FROM students ORDER BY student_id DESC LIMIT 5";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return;
            }

            try (
                PreparedStatement statement =
                    connection.prepareStatement(sql);

                ResultSet result = statement.executeQuery()
            ) {

                while (result.next()) {

                    tableModel.addRow(new Object[] {
                        result.getString("registration_number"),
                        result.getString("full_name"),
                        result.getString("status")
                    });
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to load recent students.\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Simple graphical attendance chart drawn without
    // requiring any external chart library.

    private class BarChart extends JPanel {

        BarChart() {
            setOpaque(false);
            setPreferredSize(new Dimension(350, 170));
        }

        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int left = 35;
            int bottom = getHeight() - 28;
            int chartHeight = getHeight() - 55;
            int chartWidth = getWidth() - 55;

            g2.setColor(new Color(76, 82, 110));
            g2.drawLine(left, 15, left, bottom);
            g2.drawLine(left, bottom, left + chartWidth, bottom);

            String[] labels = {
                "Present", "Absent", "Late"
            };

            Color[] colors = {
                new Color(48, 183, 137),
                RED,
                ORANGE
            };

            int[] values = getAttendanceValues();

            int max = Math.max(1,
                Math.max(values[0],
                    Math.max(values[1], values[2]))
            );

            for (int i = 0; i < 3; i++) {

                int x = left + 30 + i * (chartWidth / 3);
                int barWidth = Math.max(15, chartWidth / 8);

                int barHeight =
                    (int) ((double) values[i] / max
                    * (chartHeight - 15));

                g2.setColor(colors[i]);

                g2.fillRoundRect(
                    x,
                    bottom - barHeight,
                    barWidth,
                    barHeight,
                    9,
                    9
                );

                g2.setColor(TEXT);
                g2.setFont(new Font("SansSerif", Font.BOLD, 11));

                g2.drawString(
                    String.valueOf(values[i]),
                    x + 2,
                    bottom - barHeight - 7
                );

                g2.setColor(MUTED);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 10));

                g2.drawString(
                    labels[i],
                    x - 5,
                    bottom + 17
                );
            }

            g2.dispose();
        }
    }

    private int[] getAttendanceValues() {

        int[] values = {0, 0, 0};

        String sql =
            "SELECT attendance_status, COUNT(*) AS total "
            + "FROM attendance GROUP BY attendance_status";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return values;
            }

            try (
                Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(sql)
            ) {

                while (result.next()) {

                    String status =
                        result.getString("attendance_status");

                    int count = result.getInt("total");

                    if ("Present".equalsIgnoreCase(status)) {
                        values[0] = count;

                    } else if ("Absent".equalsIgnoreCase(status)) {
                        values[1] = count;

                    } else if ("Late".equalsIgnoreCase(status)) {
                        values[2] = count;
                    }
                }
            }

        } catch (Exception e) {
            System.out.println(
                "Attendance chart unavailable: " + e.getMessage()
            );
        }

        return values;
    }
}
