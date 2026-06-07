package view;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public final class ViewStyle {
    static final Color FOND = new Color(8, 8, 10);
    static final Color FOND_CARTE = new Color(18, 18, 20);
    static final Color CHAMP = new Color(30, 30, 32);
    static final Color ACCENT = new Color(175, 255, 0);
    static final Color ACCENT_SURVOL = new Color(145, 230, 0);
    static final Color TEXTE = Color.WHITE;
    static final Color SOUS_TEXTE = new Color(190, 190, 190);
    static final Color BORDURE = new Color(70, 70, 72);
    static final Color ERREUR = new Color(255, 90, 90);
    static final Color ROUGE = new Color(255, 90, 90);
    static final Color ORANGE = new Color(255, 170, 0);
    static final Color VERT = new Color(120, 255, 120);
    static final Color GRIS = new Color(160, 170, 180);
    static final Color TABLE_HEADER = new Color(24, 24, 27);
    static final Color TABLE_LIGNE = new Color(20, 20, 22);
    static final Color TABLE_LIGNE_ALT = new Color(28, 28, 31);
    static final Color TABLE_SELECTION = new Color(40, 70, 10);

    private ViewStyle() {
    }

    static JPanel fondPanel() {
        JPanel fond = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(5, 5, 7), 0, getHeight(), FOND_CARTE);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(175, 255, 0, 35));
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(getWidth() - 180, 30, getWidth() - 40, 0);
                g2.drawLine(20, getHeight() - 80, 180, getHeight() - 10);
                g2.dispose();
            }
        };
        fond.setBorder(new EmptyBorder(20, 22, 20, 22));
        return fond;
    }

    static JPanel cartePanel() {
        JPanel carte = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(FOND_CARTE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 28, 28);
                g2.setColor(new Color(175, 255, 0, 45));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 28, 28);
                g2.dispose();
            }
        };
        carte.setOpaque(false);
        carte.setBorder(new EmptyBorder(24, 24, 18, 24));
        return carte;
    }

    static JLabel label(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(TEXTE);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    static JTextField champTexte() {
        JTextField f = new JTextField();
        styliserChamp(f);
        return f;
    }

    static void styliserChamp(JTextField f) {
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setPreferredSize(new Dimension(220, 44));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setForeground(TEXTE);
        f.setCaretColor(ACCENT);
        f.setBackground(CHAMP);
        f.setBorder(new CompoundBorder(
                new LineBorder(BORDURE, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                f.setBorder(new CompoundBorder(
                        new LineBorder(ACCENT, 2, true),
                        new EmptyBorder(7, 11, 7, 11)
                ));
            }

            public void focusLost(FocusEvent e) {
                f.setBorder(new CompoundBorder(
                        new LineBorder(BORDURE, 1, true),
                        new EmptyBorder(8, 12, 8, 12)
                ));
            }
        });
    }

    static void styliserTextArea(JTextArea area) {
        area.setFont(new Font("SansSerif", Font.PLAIN, 13));
        area.setForeground(TEXTE);
        area.setCaretColor(ACCENT);
        area.setBackground(CHAMP);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new CompoundBorder(
                new LineBorder(BORDURE, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
    }

    static void styliserCombo(JComboBox<String> combo) {
        combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        combo.setBackground(CHAMP);
        combo.setForeground(TEXTE);
        combo.setFocusable(false);
        combo.setBorder(new CompoundBorder(
                new LineBorder(BORDURE, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));
    }

    static JButton boutonPrincipal(String texte) {
        JButton b = bouton(texte, ACCENT, ACCENT_SURVOL, Color.BLACK);
        b.setBorder(new EmptyBorder(10, 20, 10, 20));
        return b;
    }

    static JButton boutonSecondaire(String texte) {
        return bouton(texte, new Color(35, 35, 38), new Color(45, 45, 50), TEXTE);
    }

    static JButton boutonDanger(String texte) {
        return bouton(texte, new Color(35, 35, 38), new Color(50, 30, 30), ROUGE);
    }

    static JButton bouton(String texte, Color bg, Color hover, Color fg) {
        JButton b = new JButton(texte);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorder(new CompoundBorder(
                new LineBorder(new Color(175, 255, 0, 70), 1, true),
                new EmptyBorder(10, 16, 10, 16)
        ));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                b.setBackground(hover);
            }

            public void mouseExited(MouseEvent e) {
                b.setBackground(bg);
            }
        });
        return b;
    }

    static void styliserTable(JTable table) {
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(36);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setGridColor(new Color(35, 35, 38));
        table.setBackground(TABLE_LIGNE);
        table.setForeground(TEXTE);
        table.setSelectionBackground(TABLE_SELECTION);
        table.setSelectionForeground(TEXTE);
        table.setBorder(null);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 40));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setOpaque(true);
                setBackground(TABLE_HEADER);
                setForeground(TEXTE);
                setFont(new Font("SansSerif", Font.BOLD, 12));
                setHorizontalAlignment(CENTER);
                setBorder(new CompoundBorder(
                        new MatteBorder(0, 0, 1, 1, new Color(45, 45, 48)),
                        new EmptyBorder(10, 8, 10, 8)
                ));
                return this;
            }
        });
    }

    static JScrollPane scrollTable(JTable table) {
        JScrollPane sc = new JScrollPane(table);
        sc.setBorder(new CompoundBorder(
                new LineBorder(BORDURE, 1, true),
                new EmptyBorder(0, 0, 0, 0)
        ));
        sc.getViewport().setBackground(FOND_CARTE);
        sc.setBackground(FOND_CARTE);
        sc.setOpaque(false);
        return sc;
    }
}
