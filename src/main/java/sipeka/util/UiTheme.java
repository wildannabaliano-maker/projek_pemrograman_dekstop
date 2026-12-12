package sipeka.util;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.border.EmptyBorder;

public final class UiTheme {
    public static final Color BLUE = new Color(83, 160, 204);
    public static final Color BLUE_DARK = new Color(34, 112, 157);
    public static final Color BLUE_NAV = new Color(39, 116, 160);
    public static final Color BLUE_NAV_HOVER = new Color(26, 96, 137);
    public static final Color BLUE_NAV_ACTIVE = new Color(18, 77, 113);
    public static final Color BACKGROUND = new Color(245, 247, 250);
    public static final Color TEXT = new Color(36, 48, 61);
    public static final Color MUTED = new Color(112, 126, 141);
    public static final Color WHITE = Color.WHITE;
    public static final Color BORDER = new Color(222, 228, 235);
    public static final Color GREEN = new Color(226, 242, 231);
    public static final Color YELLOW = new Color(250, 243, 220);
    public static final Color PINK = new Color(247, 229, 231);
    public static final Color PURPLE = new Color(235, 232, 248);

    private UiTheme() { }

    public static Font font(float size, boolean bold) {
        return new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, Math.round(size));
    }

    /** Button skin uses BasicButtonUI so native Windows/Nimbus themes cannot wash out its colors. */
    public static JButton button(String label, boolean primary) {
        Color normal = primary ? BLUE_DARK : WHITE;
        Color hover = primary ? new Color(24, 91, 132) : new Color(235, 244, 250);
        JButton button = new JButton(label);
        button.setUI(new BasicButtonUI());
        button.setFont(font(13, true));
        button.setForeground(primary ? WHITE : BLUE_DARK);
        button.setBackground(normal);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? BLUE_DARK : new Color(164, 197, 217)),
                new EmptyBorder(9, 16, 9, 16)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent event) {
                if (button.isEnabled()) button.setBackground(hover);
            }
            @Override public void mouseExited(MouseEvent event) {
                button.setBackground(normal);
            }
        });
        return button;
    }

    public static JButton navigationButton(String label) {
        JButton button = new JButton(label);
        button.setUI(new BasicButtonUI());
        button.setFont(font(12, true));
        button.setForeground(WHITE);
        button.setBackground(BLUE_NAV);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(JButton.LEFT);
        button.setMaximumSize(new java.awt.Dimension(220, 44));
        button.setBorder(new EmptyBorder(11, 14, 11, 10));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.putClientProperty("sipeka.active", Boolean.FALSE);
        button.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent event) {
                if (button.isEnabled()) button.setBackground(Boolean.TRUE.equals(button.getClientProperty("sipeka.active")) ? BLUE_NAV_ACTIVE : BLUE_NAV_HOVER);
            }
            @Override public void mouseExited(MouseEvent event) {
                if (button.isEnabled()) button.setBackground(Boolean.TRUE.equals(button.getClientProperty("sipeka.active")) ? BLUE_NAV_ACTIVE : BLUE_NAV);
            }
        });
        return button;
    }

    public static void markNavigationButton(JButton button, boolean active) {
        button.putClientProperty("sipeka.active", active);
        button.setBackground(active ? BLUE_NAV_ACTIVE : BLUE_NAV);
        button.setBorder(active
                ? BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, WHITE), new EmptyBorder(11, 10, 11, 10))
                : new EmptyBorder(11, 14, 11, 10));
    }

    public static void styleField(JTextField field) {
        field.setFont(font(13, false));
        field.setForeground(TEXT);
        field.setBackground(WHITE);
        field.setCaretColor(BLUE_DARK);
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(8, 10, 8, 10)));
    }
}
