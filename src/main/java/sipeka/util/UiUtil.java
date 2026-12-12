package sipeka.util;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public final class UiUtil {
    private UiUtil() { }

    public static JPanel page(String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(UiTheme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel name = new JLabel(title);
        name.setFont(UiTheme.font(25, true));
        name.setForeground(UiTheme.TEXT);
        JLabel description = new JLabel(subtitle);
        description.setFont(UiTheme.font(12, false));
        description.setForeground(UiTheme.MUTED);
        JPanel texts = new JPanel(new BorderLayout(0, 5));
        texts.setOpaque(false);
        texts.add(name, BorderLayout.NORTH);
        texts.add(description, BorderLayout.CENTER);
        heading.add(texts, BorderLayout.WEST);
        panel.add(heading, BorderLayout.NORTH);
        return panel;
    }

    public static JPanel card() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UiTheme.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UiTheme.BORDER), BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        return panel;
    }

    public static JPanel actions(JButton... buttons) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);
        java.util.Arrays.stream(buttons).forEach(panel::add);
        return panel;
    }

    public static JTable table(String[] columns, List<Map<String, Object>> rows, String[] keys) {
        Object[][] data = rows.stream().map(row -> java.util.Arrays.stream(keys).map(row::get).toArray()).toArray(Object[][]::new);
        DefaultTableModel model = new DefaultTableModel(data, columns) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(34);
        table.setFont(UiTheme.font(12, false));
        table.getTableHeader().setFont(UiTheme.font(12, true));
        table.getTableHeader().setBackground(new java.awt.Color(247, 248, 250));
        table.setSelectionBackground(new java.awt.Color(222, 239, 249));
        table.setGridColor(UiTheme.BORDER);
        return table;
    }

    public static JScrollPane scroll(JTable table) {
        JScrollPane pane = new JScrollPane(table);
        pane.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        return pane;
    }

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UiTheme.font(12, true));
        label.setForeground(UiTheme.TEXT);
        return label;
    }

    public static JPanel searchBar(JTextField field, JButton search) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);
        field.setColumns(22);
        UiTheme.styleField(field);
        panel.add(field);
        panel.add(search);
        return panel;
    }

    public static JButton action(String text, boolean primary, ActionListener listener) {
        JButton button = UiTheme.button(text, primary);
        button.addActionListener(listener);
        return button;
    }
}
