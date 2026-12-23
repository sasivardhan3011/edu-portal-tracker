
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

/** Shared dark visual theme for EduTrack Swing screens. */
public final class EduTrackTheme {

    public static final Color BG = new Color(17, 19, 35);
    public static final Color SIDEBAR = new Color(13, 15, 29);
    public static final Color PANEL = new Color(31, 34, 55);
    public static final Color PANEL_ALT = new Color(39, 43, 67);

    public static final Color TEXT = new Color(242, 244, 255);
    public static final Color MUTED = new Color(164, 171, 198);

    public static final Color PURPLE = new Color(105, 76, 220);
    public static final Color BLUE = new Color(39, 145, 210);
    public static final Color CYAN = new Color(40, 164, 185);
    public static final Color ORANGE = new Color(232, 153, 43);
    public static final Color RED = new Color(220, 65, 82);

    private EduTrackTheme() {}

    public static void apply(Component component) {

        if (component instanceof JTable table) {

            table.setBackground(PANEL);
            table.setForeground(TEXT);

            table.setSelectionBackground(new Color(78, 67, 145));
            table.setSelectionForeground(Color.WHITE);

            table.setGridColor(new Color(57, 62, 88));
            table.setRowHeight(31);
            table.setFillsViewportHeight(true);

            JTableHeader header = table.getTableHeader();

            if (header != null) {
                header.setBackground(new Color(24, 27, 47));
                header.setForeground(Color.WHITE);
                header.setFont(
                    new Font("SansSerif", Font.BOLD, 13)
                );

                header.setPreferredSize(
                    new Dimension(header.getWidth(), 38)
                );
            }

        } else if (
            component instanceof JTextField ||
            component instanceof JPasswordField ||
            component instanceof JTextArea ||
            component instanceof JComboBox<?>
        ) {

            component.setBackground(PANEL_ALT);
            component.setForeground(TEXT);

            if (component instanceof JComponent jc) {
                jc.setBorder(new CompoundBorder(
                    new LineBorder(
                        new Color(70, 77, 110), 1, true
                    ),
                    new EmptyBorder(7, 9, 7, 9)
                ));
            }

        } else if (component instanceof JButton button) {

            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);

            button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            );

        } else if (component instanceof JLabel label) {

            Color old = label.getForeground();

            if (old == null ||
                old.equals(new Color(22, 26, 55)) ||
                old.equals(new Color(105, 110, 130)) ||
                old.equals(new Color(115, 120, 140)) ||
                old.equals(new Color(120, 125, 145)) ||
                old.equals(Color.BLACK)) {

                label.setForeground(TEXT);
            }

        } else if (component instanceof JPanel panel) {

            Color old = panel.getBackground();

            if (old == null ||
                old.equals(Color.WHITE) ||
                old.equals(new Color(246, 247, 252))) {

                panel.setBackground(PANEL);

            } else if (old.equals(new Color(22, 26, 55))) {

                panel.setBackground(SIDEBAR);
            }

        } else if (component instanceof JViewport viewport) {

            viewport.setBackground(PANEL);

        } else if (component instanceof JScrollPane scroll) {

            scroll.setBackground(PANEL);
            scroll.getViewport().setBackground(PANEL);

            scroll.setBorder(
                new LineBorder(new Color(57, 62, 88), 1)
            );
        }

        if (component instanceof Container container) {

            for (Component child : container.getComponents()) {
                apply(child);
            }
        }
    }
}
