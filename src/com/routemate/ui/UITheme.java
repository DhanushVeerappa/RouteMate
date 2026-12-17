package com.routemate.ui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Clean, formal mobile-portrait dark UI theme (9:16 ratio) with crisp sans-serif typography,
 * smooth borderless rounded tables, and custom accent buttons.
 */
public final class UITheme {
    public static final int PHONE_WIDTH = 440;
    public static final int PHONE_HEIGHT = 785;

    public static final Color BG_CANVAS = new Color(11, 13, 18);
    public static final Color BG_RAIL = new Color(16, 19, 26);
    public static final Color BG_CARD = new Color(24, 28, 37);
    public static final Color BG_CARD_ALT = new Color(30, 35, 47);
    public static final Color BG_ELEVATED = new Color(38, 44, 58);
    public static final Color BG_INPUT = new Color(15, 18, 24);
    public static final Color MIDNIGHT_BLUE = new Color(19, 28, 49);
    public static final Color BORDER_SOFT = new Color(52, 61, 78);

    public static final Color ACCENT_TEAL = new Color(13, 148, 136);
    public static final Color ACCENT_SOFT_BLUE = new Color(125, 168, 224);
    public static final Color ACCENT_BLUE = new Color(59, 130, 246);
    public static final Color ACCENT_GREEN = new Color(16, 185, 129);
    public static final Color ACCENT_RED = new Color(239, 68, 68);

    public static final Color TEXT_WHITE = new Color(248, 250, 252);
    public static final Color TEXT_GRAY = new Color(176, 184, 199);
    public static final Color TEXT_DIM = new Color(122, 131, 148);

    private static final String RESOLVED_FAMILY = resolveFormalFontFamily();

    public static final Font FONT_BRAND = uiFont(Font.BOLD, 18);
    public static final Font FONT_TITLE = uiFont(Font.BOLD, 15);
    public static final Font FONT_SECTION = uiFont(Font.BOLD, 12);
    public static final Font FONT_BODY = uiFont(Font.PLAIN, 12);
    public static final Font FONT_BODY_BOLD = uiFont(Font.BOLD, 12);
    public static final Font FONT_TABLE = uiFont(Font.BOLD, 12);
    public static final Font FONT_TABLE_HDR = uiFont(Font.BOLD, 11);
    public static final Font FONT_SMALL = uiFont(Font.BOLD, 11);

    private UITheme() {}

    private static String resolveFormalFontFamily() {
        String[] preferred = {"Inter", "Poppins", "Plus Jakarta Sans", "Segoe UI", "Roboto", "Helvetica Neue"};
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        String[] available = ge.getAvailableFontFamilyNames();
        for (String want : preferred) {
            for (String sys : available) {
                if (sys.equalsIgnoreCase(want) || sys.toLowerCase().startsWith(want.toLowerCase())) {
                    return sys;
                }
            }
        }
        return "SansSerif";
    }

    public static Font uiFont(int style, int size) {
        return new Font(RESOLVED_FAMILY, style, size);
    }

    public static void applyThemeDefaults() {
        UIManager.put("Panel.background", BG_CANVAS);
        UIManager.put("Label.foreground", TEXT_WHITE);
        UIManager.put("Label.font", FONT_BODY_BOLD);
        UIManager.put("TextField.background", BG_INPUT);
        UIManager.put("TextField.foreground", TEXT_WHITE);
        UIManager.put("TextField.caretForeground", TEXT_WHITE);
        UIManager.put("TextField.font", FONT_BODY_BOLD);
        UIManager.put("PasswordField.background", BG_INPUT);
        UIManager.put("PasswordField.foreground", TEXT_WHITE);
        UIManager.put("PasswordField.caretForeground", TEXT_WHITE);
        UIManager.put("PasswordField.font", FONT_BODY_BOLD);
        UIManager.put("TextArea.background", BG_INPUT);
        UIManager.put("TextArea.foreground", TEXT_WHITE);
        UIManager.put("TextArea.caretForeground", TEXT_WHITE);
        UIManager.put("TextArea.font", FONT_BODY_BOLD);
        UIManager.put("ComboBox.background", MIDNIGHT_BLUE);
        UIManager.put("ComboBox.foreground", TEXT_WHITE);
        UIManager.put("ComboBox.font", FONT_BODY_BOLD);
        UIManager.put("Spinner.background", MIDNIGHT_BLUE);
        UIManager.put("Spinner.foreground", TEXT_WHITE);
        UIManager.put("Spinner.font", FONT_BODY_BOLD);
        UIManager.put("FormattedTextField.background", MIDNIGHT_BLUE);
        UIManager.put("FormattedTextField.foreground", TEXT_WHITE);
        UIManager.put("FormattedTextField.caretForeground", TEXT_WHITE);
        UIManager.put("ScrollPane.background", BG_CARD);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("Viewport.background", BG_CARD);
        UIManager.put("OptionPane.background", BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_WHITE);
        UIManager.put("OptionPane.messageFont", FONT_BODY_BOLD);
    }

    public static JButton primaryButton(String text) {
        return roundedButton(text, ACCENT_BLUE, TEXT_WHITE, 16);
    }

    public static JButton tealButton(String text) {
        return roundedButton(text, ACCENT_TEAL, TEXT_WHITE, 16);
    }

    public static JButton softLightBlueButton(String text) {
        return roundedButton(text, ACCENT_SOFT_BLUE, new Color(10, 15, 25), 16);
    }

    public static JButton lightButton(String text) {
        return roundedButton(text, TEXT_WHITE, BG_CANVAS, 16);
    }

    public static JButton successButton(String text) {
        return roundedButton(text, ACCENT_GREEN, TEXT_WHITE, 16);
    }

    public static JButton dangerButton(String text) {
        return roundedButton(text, new Color(62, 24, 29), new Color(252, 165, 165), 16);
    }

    public static JButton ghostButton(String text) {
        return roundedButton(text, BG_ELEVATED, TEXT_WHITE, 16);
    }

    private static JButton roundedButton(String text, Color bg, Color fg, int arc) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? bg.darker() : bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), arc, arc));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(fg);
        btn.setFont(FONT_SECTION);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setBorder(new EmptyBorder(7, 11, 7, 11));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JPanel curvedCard(int arc) {
        return curvedCard(arc, BG_CARD, BORDER_SOFT);
    }

    public static JPanel curvedCard(int arc, Color fill, Color border) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fill);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, arc, arc));
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2f, getHeight() - 2f, arc, arc));
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        return panel;
    }

    public static void styleCurvedInput(JTextField field) {
        styleCurvedInput(field, BG_INPUT);
    }

    public static void styleCurvedInput(JTextField field, Color fillBg) {
        field.setOpaque(true);
        field.setBackground(fillBg);
        field.setForeground(TEXT_WHITE);
        field.setCaretColor(TEXT_WHITE);
        field.setFont(FONT_BODY_BOLD);
        field.setBorder(new RoundedLineBorder(BORDER_SOFT, 14, 6, 9));
    }

    public static void styleMidnightSpinner(JSpinner spinner) {
        spinner.setOpaque(true);
        spinner.setBackground(MIDNIGHT_BLUE);
        spinner.setForeground(TEXT_WHITE);
        spinner.setBorder(new RoundedLineBorder(BORDER_SOFT, 14, 4, 8));
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JFormattedTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setOpaque(true);
            tf.setBackground(MIDNIGHT_BLUE);
            tf.setForeground(TEXT_WHITE);
            tf.setCaretColor(TEXT_WHITE);
            tf.setFont(FONT_BODY_BOLD);
            tf.setHorizontalAlignment(SwingConstants.CENTER);
        }
        for (Component child : spinner.getComponents()) {
            if (child instanceof JButton) {
                child.setBackground(new Color(29, 43, 74));
                child.setForeground(TEXT_WHITE);
            }
        }
    }

    public static void styleMidnightCombo(JComboBox<?> combo) {
        combo.setBackground(MIDNIGHT_BLUE);
        combo.setForeground(TEXT_WHITE);
        combo.setFont(FONT_BODY_BOLD);
        combo.setBorder(new RoundedLineBorder(BORDER_SOFT, 14, 4, 8));
    }

    public static void setInputEditableState(JTextField field, boolean editable) {
        field.setEditable(editable);
        field.setEnabled(true);
        field.setForeground(editable ? TEXT_WHITE : TEXT_GRAY);
    }

    public static JPanel createRoundedTableWrapper(JTable table) {
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_WHITE);
        table.setFont(FONT_TABLE);
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setShowHorizontalLines(false);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(ACCENT_BLUE);
        table.setSelectionForeground(TEXT_WHITE);
        table.setFillsViewportHeight(true);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BG_CARD : BG_CARD_ALT);
                    c.setForeground(TEXT_WHITE);
                }
                setFont(FONT_TABLE);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, cellRenderer);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(BG_RAIL);
        header.setForeground(TEXT_GRAY);
        header.setFont(FONT_TABLE_HDR);
        header.setPreferredSize(new Dimension(header.getWidth(), 32));
        header.setBorder(BorderFactory.createEmptyBorder());
        header.setDefaultRenderer((tbl, value, isSelected, hasFocus, row, col) -> {
            JLabel lbl = new JLabel(value == null ? "" : value.toString());
            lbl.setOpaque(true);
            lbl.setBackground(BG_RAIL);
            lbl.setForeground(TEXT_GRAY);
            lbl.setFont(FONT_TABLE_HDR);
            lbl.setBorder(new EmptyBorder(5, 8, 5, 8));
            return lbl;
        });

        JScrollPane scroll = new JScrollPane(table) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setClip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BG_CARD);

        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 18, 18));
                g2.setColor(BORDER_SOFT);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2f, getHeight() - 2f, 18, 18));
                g2.dispose();
            }
        };
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(4, 4, 4, 4));
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    public static class RoundedLineBorder extends AbstractBorder {
        private final Color color;
        private final int arc;
        private final int vPad;
        private final int hPad;

        public RoundedLineBorder(Color color, int arc, int vPad, int hPad) {
            this.color = color;
            this.arc = arc;
            this.vPad = vPad;
            this.hPad = hPad;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, width - 1.5f, height - 1.5f, arc, arc));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(vPad, hPad, vPad, hPad);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(vPad, hPad, vPad, hPad);
            return insets;
        }
    }
}
