package sipeka.util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public final class Ui {
    public static final Color BLUE = new Color(83, 157, 199);
    public static final Color DARK_BLUE = new Color(51, 126, 171);
    public static final Color BG = new Color(245, 247, 249);
    public static final Color TEXT = new Color(45, 55, 65);
    public static final Color MUTED = new Color(125, 136, 145);
    public static final Color WHITE = Color.WHITE;
    private Ui() { }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 22));
        label.setForeground(TEXT);
        return label;
    }

    public static JButton button(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(primary ? Color.WHITE : TEXT);
        button.setBackground(primary ? BLUE : new Color(235, 240, 244));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(9, 15, 9, 15));
        button.setOpaque(true);
        return button;
    }

    public static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 234, 238)),
                new EmptyBorder(16, 16, 16, 16)));
        return panel;
    }

    public static JTextField field(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(214, 222, 228)),
                new EmptyBorder(8, 9, 8, 9)));
        return field;
    }

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(MUTED);
        return label;
    }

    public static void setFontTree(Component component) {
        component.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        if (component instanceof java.awt.Container container) {
            java.awt.Component[] children = container.getComponents();
            int count = children.length;
            int index = 0;
            if (index < count) setFontTree(children[index++]);
            if (index < count) setFontTree(children[index++]);
            if (index < count) setFontTree(children[index++]);
            if (index < count) setFontTree(children[index++]);
            if (index < count) setFontTree(children[index++]);
            if (index < count) setFontTree(children[index++]);
            if (index < count) setFontTree(children[index++]);
            if (index < count) setFontTree(children[index++]);
        }
    }
}
