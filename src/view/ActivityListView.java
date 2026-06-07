package view;

import controller.ActiviteController;
import controller.ControllerException;
import model.Activite;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Panel liste des activités — inséré dans AdminDashboardView.
 */
public class ActivityListView extends JPanel {

    private final JFrame parent;
    private final ActiviteController ctrl = new ActiviteController();

    private JTable table;
    private DefaultTableModel modele;
    private JTextField champRecherche;
    private List<Activite> activites;
    private List<Activite> activitesAffichees;

    private static final String[] COLS = {"#", "Nom", "Description", "Statut"};

    // ── Palette thème sombre / vert néon ─────────────────────────────────
    private static final Color COULEUR_FOND = new Color(8, 8, 10);
    private static final Color COULEUR_FOND_CARTE = new Color(18, 18, 20);
    private static final Color COULEUR_ACCENT = new Color(175, 255, 0);
    private static final Color COULEUR_ACCENT_SURVOL = new Color(145, 230, 0);
    private static final Color COULEUR_TEXTE = Color.WHITE;
    private static final Color COULEUR_SOUS_TEXTE = new Color(190, 190, 190);

    private static final Color COULEUR_TABLE_HEADER = new Color(24, 24, 27);
    private static final Color COULEUR_TABLE_LIGNE = new Color(20, 20, 22);
    private static final Color COULEUR_TABLE_LIGNE_ALT = new Color(28, 28, 31);
    private static final Color COULEUR_TABLE_SELECTION = new Color(40, 70, 10);

    private static final Color C_VERT = new Color(120, 255, 120);
    private static final Color C_ROUGE = new Color(255, 90, 90);

    public ActivityListView(JFrame parent) {
        this.parent = parent;

        setLayout(new BorderLayout(0, 12));
        setOpaque(false);
        setBorder(new EmptyBorder(0, 0, 0, 0));

        add(construireBarre(), BorderLayout.NORTH);
        add(construireTable(), BorderLayout.CENTER);

        chargerDonnees();
    }

    private JPanel construireBarre() {
        JPanel barre = new JPanel(new BorderLayout(12, 0));
        barre.setOpaque(false);
        barre.setBorder(new EmptyBorder(0, 0, 10, 0));

        JPanel blocRecherche = new JPanel();
        blocRecherche.setOpaque(false);
        blocRecherche.setLayout(new BoxLayout(blocRecherche, BoxLayout.Y_AXIS));

        JLabel lblRecherche = new JLabel("Rechercher");
        lblRecherche.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblRecherche.setForeground(COULEUR_ACCENT);
        lblRecherche.setAlignmentX(Component.LEFT_ALIGNMENT);

        champRecherche = new JTextField();
        champRecherche.setFont(new Font("SansSerif", Font.PLAIN, 13));
        champRecherche.setToolTipText("Rechercher par nom...");
        champRecherche.setForeground(COULEUR_TEXTE);
        champRecherche.setCaretColor(COULEUR_ACCENT);
        champRecherche.setBackground(new Color(30, 30, 32));
        champRecherche.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(70, 70, 72), 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        champRecherche.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        champRecherche.setAlignmentX(Component.LEFT_ALIGNMENT);

        champRecherche.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                champRecherche.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(COULEUR_ACCENT, 2, true),
                        new EmptyBorder(9, 11, 9, 11)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                champRecherche.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(70, 70, 72), 1, true),
                        new EmptyBorder(10, 12, 10, 12)
                ));
            }
        });

        champRecherche.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {
                    public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrer(); }
                    public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrer(); }
                    public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrer(); }
                });

        blocRecherche.add(lblRecherche);
        blocRecherche.add(Box.createVerticalStrut(6));
        blocRecherche.add(champRecherche);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        btns.add(btn("＋ Ajouter", COULEUR_ACCENT, COULEUR_ACCENT_SURVOL, Color.BLACK, e -> ouvrirForm(null)));
        btns.add(btn("✎ Modifier", new Color(30, 30, 34), new Color(40, 40, 46), COULEUR_TEXTE, e -> onModifier()));
        btns.add(btn("✕ Supprimer", new Color(30, 30, 34), new Color(50, 30, 30), C_ROUGE, e -> onSupprimer()));
        btns.add(btn("📋 Voir séances", new Color(30, 30, 34), new Color(46, 28, 58), COULEUR_TEXTE, e -> voirSeances()));

        barre.add(blocRecherche, BorderLayout.CENTER);
        barre.add(btns, BorderLayout.EAST);

        return barre;
    }

    private JScrollPane construireTable() {
        modele = new DefaultTableModel(COLS, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(modele);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(36);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setGridColor(new Color(35, 35, 38));
        table.setBackground(COULEUR_TABLE_LIGNE);
        table.setForeground(COULEUR_TEXTE);
        table.setSelectionBackground(COULEUR_TABLE_SELECTION);
        table.setSelectionForeground(Color.WHITE);
        table.setBorder(null);

        // Important : pour que le tableau remplisse toute la largeur
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 40));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int column) {

                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setOpaque(true);
                setBackground(COULEUR_TABLE_HEADER);
                setForeground(COULEUR_TEXTE);
                setFont(new Font("SansSerif", Font.BOLD, 12));
                setHorizontalAlignment(CENTER);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(45, 45, 48)),
                        new EmptyBorder(10, 8, 10, 8)
                ));
                return this;
            }
        });

        int[] w = {50, 220, 420, 110};
        for (int i = 0; i < w.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        }

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {

                super.getTableCellRendererComponent(t, v, sel, foc, row, col);

                if (sel) {
                    setBackground(COULEUR_TABLE_SELECTION);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(row % 2 == 0 ? COULEUR_TABLE_LIGNE : COULEUR_TABLE_LIGNE_ALT);
                    setForeground(COULEUR_TEXTE);
                }

                setFont(new Font("SansSerif", Font.PLAIN, 13));
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

                if (col == 0 || col == 3) {
                    setHorizontalAlignment(CENTER);
                } else {
                    setHorizontalAlignment(LEFT);
                }

                if (col == 3) {
                    String statut = String.valueOf(v);
                    setFont(getFont().deriveFont(Font.BOLD));
                    if ("Actif".equalsIgnoreCase(statut)) {
                        setForeground(C_VERT);
                    } else {
                        setForeground(C_ROUGE);
                    }
                }

                return this;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) voirSeances();
            }
        });

        JScrollPane sc = new JScrollPane(table);
        sc.setBorder(new CompoundBorder(
                new LineBorder(new Color(70, 70, 72), 1, true),
                new EmptyBorder(0, 0, 0, 0)
        ));
        sc.getViewport().setBackground(COULEUR_FOND_CARTE);
        sc.setBackground(COULEUR_FOND_CARTE);
        sc.setOpaque(false);

        // Important aussi pour bien remplir l'espace disponible
        sc.setPreferredSize(new Dimension(0, 0));

        return sc;
    }

    public void chargerDonnees() {
        try {
            activites = ctrl.obtenirToutesLesActivites();
            remplirModele(activites);
        } catch (ControllerException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrer() {
        String t = champRecherche.getText().toLowerCase().trim();
        if (t.isEmpty() || activites == null) {
            remplirModele(activites);
            return;
        }

        remplirModele(activites.stream()
                .filter(a -> a.getNom().toLowerCase().contains(t))
                .collect(java.util.stream.Collectors.toList()));
    }

    private void remplirModele(List<Activite> liste) {
        modele.setRowCount(0);
        activitesAffichees = liste;

        if (liste == null) return;

        for (int i = 0; i < liste.size(); i++) {
            Activite a = liste.get(i);
            modele.addRow(new Object[]{
                    i + 1,
                    a.getNom(),
                    a.getDescription() != null ? a.getDescription() : "—",
                    a.isActif() ? "Actif" : "Inactif"
            });
        }
    }

    private void onModifier() {
        Activite a = getSelection();
        if (a == null) {
            info("Sélectionnez une activité à modifier.");
            return;
        }
        ouvrirForm(a);
    }

    private void onSupprimer() {
        Activite a = getSelection();
        if (a == null) {
            info("Sélectionnez une activité à supprimer.");
            return;
        }

        int rep = JOptionPane.showConfirmDialog(
                parent,
                "Supprimer '" + a.getNom() + "' ? Toutes ses séances seront supprimées.",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (rep != JOptionPane.YES_OPTION) return;

        try {
            ctrl.supprimerActivite(a.getId());
            chargerDonnees();
            info("Activité supprimée.");
        } catch (ControllerException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void voirSeances() {
        Activite a = getSelection();
        if (a == null) {
            info("Sélectionnez une activité.");
            return;
        }
        new SeanceListView(parent, a).setVisible(true);
    }

    private void ouvrirForm(Activite a) {
        new ActivityFormView(parent, a).setVisible(true);
        chargerDonnees();
    }

    private Activite getSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || activitesAffichees == null || row >= activitesAffichees.size()) return null;

        return activitesAffichees.get(row);
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    private JButton btn(String label, Color bg, Color hover, Color fg, java.awt.event.ActionListener action) {
        JButton b = new JButton(label);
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

        b.addActionListener(action);

        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setBackground(bg);
            }
        });

        return b;
    }
}