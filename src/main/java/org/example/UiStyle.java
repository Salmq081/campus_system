package org.example;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;

// One place for colours, fonts and small styled components, so every screen looks the same
final class UiStyle {
    private UiStyle() {
    }

    // ---------- palette ----------
    static final Color BACKGROUND = new Color(0xF3F5F9);
    static final Color SURFACE = Color.WHITE;
    static final Color BORDER = new Color(0xDFE3EB);
    static final Color TEXT = new Color(0x1F2937);
    static final Color MUTED = new Color(0x6B7280);
    static final Color ACCENT = new Color(0x3B6FF5);
    static final Color ACCENT_DARK = new Color(0x2C57CC);
    static final Color SIDEBAR = new Color(0x18233C);
    static final Color SIDEBAR_HOVER = new Color(0x233252);
    static final Color DANGER = new Color(0xDC3C42);
    static final Color GREEN = new Color(0x1E8E5A);
    static final Color AMBER = new Color(0xB7791F);
    static final Color GREY = new Color(0x6B7280);
    private static final Color ROW_ALT = new Color(0xF8FAFD);
    private static final Color ROW_SELECTED = new Color(0xDDE7FF);

    static String fontName = "SansSerif";

    static Font font(int style, float size) {
        return new Font(fontName, style, 1).deriveFont(style, size);
    }

    // ---------- global look ----------
    static void install() {
        Set<String> installed = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String candidate : new String[]{"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Noto Sans", "DejaVu Sans"}) {
            if (installed.contains(candidate)) {
                fontName = candidate;
                break;
            }
        }

        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if (info.getName().equals("Nimbus")) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // the default look is fine too
        }

        UIManager.put("control", BACKGROUND);
        UIManager.put("nimbusBase", new Color(0x2F4B8F));
        UIManager.put("nimbusBlueGrey", new Color(0xA9B4C8));
        UIManager.put("nimbusFocus", ACCENT);
        UIManager.put("nimbusSelectionBackground", ACCENT);
        UIManager.put("text", TEXT);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("TextField.background", SURFACE);
        UIManager.put("TextArea.background", SURFACE);
        UIManager.put("PasswordField.background", SURFACE);
        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("Spinner.background", SURFACE);
        UIManager.put("List.background", SURFACE);
        UIManager.put("Tree.background", SURFACE);
        UIManager.put("Table.background", SURFACE);
        UIManager.put("ScrollPane.background", SURFACE);
        UIManager.put("Tree.rowHeight", 26);
        UIManager.put("List.cellHeight", 26);

        // one font everywhere
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            if (key.toString().toLowerCase().endsWith("font") && UIManager.get(key) instanceof Font) {
                UIManager.put(key, new FontUIResource(font(Font.PLAIN, 13f)));
            }
        }
    }

    // ---------- layout helpers ----------
    static Border padding(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    // white rounded-looking card with a thin border
    static JPanel card(java.awt.LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), padding(12, 14, 12, 14)));
        return panel;
    }

    static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        label.setFont(font(Font.BOLD, 12f));
        return label;
    }

    static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(font(Font.BOLD, 20f));
        return label;
    }

    static JLabel subtitle(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        label.setFont(font(Font.PLAIN, 13f));
        return label;
    }

    static JScrollPane scroll(JComponent view) {
        JScrollPane pane = new JScrollPane(view);
        pane.setBorder(BorderFactory.createLineBorder(BORDER));
        pane.getViewport().setBackground(SURFACE);
        return pane;
    }


    // FlowLayout that really wraps onto more rows (and reports the taller size) when the window is narrow
    static class WrapLayout extends java.awt.FlowLayout {
        WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(java.awt.Container target) {
            return layoutSize(target);
        }

        @Override
        public Dimension minimumLayoutSize(java.awt.Container target) {
            return layoutSize(target);
        }

        private Dimension layoutSize(java.awt.Container target) {
            synchronized (target.getTreeLock()) {
                int width = target.getWidth();
                if (width == 0) {
                    width = Integer.MAX_VALUE;
                }
                java.awt.Insets insets = target.getInsets();
                int maxWidth = width - insets.left - insets.right - getHgap() * 2;
                int x = 0;
                int rowHeight = 0;
                int height = insets.top + insets.bottom + getVgap() * 2;
                int widest = 0;
                for (Component c : target.getComponents()) {
                    if (!c.isVisible()) continue;
                    Dimension d = c.getPreferredSize();
                    if (x > 0 && x + d.width > maxWidth) {
                        height += rowHeight + getVgap();
                        widest = Math.max(widest, x);
                        x = 0;
                        rowHeight = 0;
                    }
                    x += d.width + getHgap();
                    rowHeight = Math.max(rowHeight, d.height);
                }
                height += rowHeight;
                widest = Math.max(widest, x);
                return new Dimension(widest + insets.left + insets.right, height);
            }
        }
    }

    static void widths(JTable table, int... widths) {
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    // ---------- buttons ----------
    enum Kind {PRIMARY, SECONDARY, DANGER}

    static JButton button(String text, Kind kind) {
        return new StyledButton(text, kind);
    }

    static JButton button(String text) {
        return new StyledButton(text, Kind.SECONDARY);
    }

    static JButton primary(String text) {
        return new StyledButton(text, Kind.PRIMARY);
    }

    static JButton danger(String text) {
        return new StyledButton(text, Kind.DANGER);
    }

    private static class StyledButton extends JButton {
        private final Kind kind;
        private boolean hover;

        StyledButton(String text, Kind kind) {
            super(text);
            this.kind = kind;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setFont(font(Font.BOLD, 13f));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(padding(8, 16, 8, 16));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width + 4, Math.max(d.height, 36));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color fill;
            Color text;
            Color line = null;
            boolean down = getModel().isArmed();
            switch (kind) {
                case PRIMARY:
                    fill = down ? ACCENT_DARK.darker() : hover ? ACCENT_DARK : ACCENT;
                    text = Color.WHITE;
                    break;
                case DANGER:
                    fill = hover ? new Color(0xFDE8E9) : Color.WHITE;
                    text = DANGER;
                    line = new Color(0xF2B8BB);
                    break;
                default:
                    fill = down ? new Color(0xE3E8F2) : hover ? new Color(0xEEF2FA) : Color.WHITE;
                    text = TEXT;
                    line = BORDER;
            }
            if (!isEnabled()) {
                fill = new Color(0xEEF0F4);
                text = new Color(0x9CA3AF);
            }

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            if (line != null) {
                g2.setColor(line);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }

            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(text);
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }

    // ---------- tables ----------
    static void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(0xEEF1F6));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(ROW_SELECTED);
        table.setSelectionForeground(TEXT);
        table.setFont(font(Font.PLAIN, 13f));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(100, 36));
        header.setDefaultRenderer(new HeaderRenderer());

        table.setDefaultRenderer(Object.class, new CellRenderer());
        table.setDefaultRenderer(Integer.class, new CellRenderer());
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setBackground(new Color(0xEDF0F7));
            setForeground(new Color(0x4B5563));
            setFont(font(Font.BOLD, 12f));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER), padding(0, 10, 0, 10)));
            return this;
        }
    }

    // colours for status words: green = good, amber = waiting, red = problem, grey = finished
    private static Color statusColor(String text) {
        switch (text) {
            case "Free":
            case "Yes":
            case "Confirmed":
            case "Checked-in":
                return GREEN;
            case "Pending":
                return AMBER;
            case "Cancelled":
            case "Rejected":
            case "Already reserved.":
            case "Under maintenance.":
                return DANGER;
            case "No-show":
                return GREY;
            default:
                if (text.startsWith("Closed (") || text.equals("This time is in the past.")
                        || text.equals("End time must be after start time.")) {
                    return DANGER;
                }
                return null;
        }
    }

    private static class CellRenderer extends DefaultTableCellRenderer {
        private Color pill;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column);
            setBorder(padding(0, 8, 0, 8));
            setFont(font(Font.PLAIN, 13f));
            setBackground(selected ? ROW_SELECTED : (row % 2 == 0 ? SURFACE : ROW_ALT));
            setForeground(TEXT);
            pill = null;

            String text = value == null ? "" : value.toString();
            setToolTipText(text.length() > 18 ? text : null);
            Color color = statusColor(text);
            String columnName = table.getColumnName(column);
            if (color != null && !columnName.equals("Open hours")) {
                pill = color;
                setForeground(color);
                setFont(font(Font.BOLD, 12f));
            } else if (columnName.equals("Can I book?") && !text.equals("Yes")) {
                setForeground(DANGER);
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (pill != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                FontMetrics fm = g2.getFontMetrics(getFont());
                int w = Math.min(fm.stringWidth(getText()) + 18, getWidth() - 10);
                int h = 22;
                int y = (getHeight() - h) / 2;
                g2.setColor(new Color(pill.getRed(), pill.getGreen(), pill.getBlue(), 28));
                g2.fillRoundRect(6, y, w, h, h, h);
                g2.dispose();
                setBackground(new Color(0, 0, 0, 0));
                setOpaque(false);
                super.paintComponent(g);
                setOpaque(true);
            } else {
                super.paintComponent(g);
            }
        }
    }
}
