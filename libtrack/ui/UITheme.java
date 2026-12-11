package libtrack.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/** Colours, fonts and small component factories shared by every LibTrack screen. */
public final class UITheme {

    public static final Color INK = new Color(0x12, 0x26, 0x3A);
    public static final Color ACCENT = new Color(0x1E, 0x60, 0x91);
    public static final Color ACCENT_DARK = new Color(0x16, 0x48, 0x6E);
    public static final Color PAPER = new Color(0xF2, 0xF5, 0xF9);
    public static final Color SURFACE = Color.WHITE;
    public static final Color LINE = new Color(0xD6, 0xDE, 0xE8);
    public static final Color MUTED = new Color(0x5B, 0x6B, 0x7C);
    public static final Color AVAILABLE = new Color(0x1F, 0x7A, 0x52);
    public static final Color BORROWED = new Color(0xB0, 0x4A, 0x2E);

    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 20);
    public static final Font HEADING = new Font("SansSerif", Font.BOLD, 15);
    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font BODY_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font SMALL = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font STAT = new Font("SansSerif", Font.BOLD, 28);

    private UITheme() {
    }

    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(HEADING);
        label.setForeground(INK);
        return label;
    }

    public static JLabel caption(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SMALL);
        label.setForeground(MUTED);
        return label;
    }

    public static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BODY_BOLD);
        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        // Nimbus paints its own button fill, so let the opaque background show instead.
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static JButton quietButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BODY);
        button.setBackground(SURFACE);
        button.setForeground(INK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static JTextField textField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        return field;
    }

    /** A white card with a hairline border, used to group content on every tab. */
    public static JPanel card() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        return panel;
    }

    /** Big-number tile for the dashboard. */
    public static JPanel statTile(String value, String label, Color valueColor) {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 4));
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, valueColor),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));

        JLabel number = new JLabel(value);
        number.setFont(STAT);
        number.setForeground(valueColor);

        JLabel text = new JLabel(label);
        text.setFont(SMALL);
        text.setForeground(MUTED);

        panel.add(number);
        panel.add(text);
        return panel;
    }

    /** Consistent table styling: taller rows, flat header, no built-in row sorter. */
    public static void styleTable(JTable table) {
        table.setFont(BODY);
        table.setRowHeight(28);
        table.setGridColor(LINE);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(0xDD, 0xE9, 0xF4));
        table.setSelectionForeground(INK);
        table.setAutoCreateRowSorter(false);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(BODY_BOLD);
        header.setBackground(PAPER);
        header.setForeground(INK);
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE));
    }

    /** Paints Available in green and Borrowed in rust so status reads at a glance. */
    public static DefaultTableCellRenderer statusRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String text = value == null ? "" : value.toString();
                if (!isSelected) {
                    component.setForeground("Available".equals(text) || "Returned".equals(text) ? AVAILABLE : BORROWED);
                }
                component.setFont(BODY_BOLD);
                setHorizontalAlignment(SwingConstants.LEFT);
                return component;
            }
        };
    }
}
