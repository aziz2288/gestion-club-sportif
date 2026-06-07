package view;

import controller.ControllerException;
import controller.SeanceController;
import DAO.DAOException;
import DAO.ParticipationDAO;
import model.Activite;
import model.Seance;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class SeanceListView extends JDialog {

    private final Activite activite;
    private final SeanceController ctrl = new SeanceController();
    private final ParticipationDAO participationDAO = new ParticipationDAO();

    private JTable table;
    private DefaultTableModel modele;
    private List<Seance> seances;

    private static final String[] COLS = {
            "#", "Date", "Début", "Fin", "Salle", "Capacité", "Places restantes"
    };

    // ── Palette thème sombre / vert néon ─────────────────────────────────
    private static final Color COULEUR_FOND = new Color(8, 8, 10);
    private static final Color COULEUR_FOND_CARTE = new Color(18, 18, 20);
    private static final Color COULEUR_CARTE_FORM = new Color(22, 22, 24);
    private static final Color COULEUR_BORDURE = new Color(80, 220, 0);
    private static final Color COULEUR_ACCENT = new Color(175, 255, 0);
    private static final Color COULEUR_ACCENT_SURVOL = new Color(145, 230, 0);
    private static final Color COULEUR_TEXTE = Color.WHITE;
    private static final Color COULEUR_SOUS_TEXTE = new Color(190, 190, 190);
    private static final Color COULEUR_ERREUR = new Color(255, 90, 90);
    private static final Color COULEUR_CHAMP = new Color(240, 240, 240);

    private static final Color COULEUR_TABLE_HEADER = new Color(24, 24, 27);
    private static final Color COULEUR_TABLE_LIGNE = new Color(20, 20, 22);
    private static final Color COULEUR_TABLE_LIGNE_ALT = new Color(28, 28, 31);
    private static final Color COULEUR_TABLE_SELECTION = new Color(40, 70, 10);

    private static final Color C_ROUGE = new Color(255, 90, 90);
    private static final Color C_VERT = new Color(120, 255, 120);
    private static final Color C_ORANGE = new Color(255, 180, 70);

    public SeanceListView(JFrame parent, Activite activite) {
        super(parent, "Séances — " + activite.getNom(), true);
        this.activite = activite;

        initialiserFenetre(parent);
        initialiserComposants();
        chargerDonnees();
    }

    private void initialiserFenetre(JFrame parent) {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1080, 680);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(parent);
        setResizable(false);
        setLayout(new BorderLayout());
    }

    private void initialiserComposants() {
        JPanel fond = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(5, 5, 7),
                        0, getHeight(), new Color(18, 18, 20)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setStroke(new BasicStroke(2f));
                g2.setColor(new Color(175, 255, 0, 45));
                g2.drawLine(getWidth() - 240, 45, getWidth() - 40, 10);
                g2.drawLine(getWidth() - 280, 95, getWidth() - 80, 40);
                g2.drawLine(40, getHeight() - 120, 220, getHeight() - 30);

                g2.dispose();
            }
        };
        fond.setBorder(new EmptyBorder(20, 24, 20, 24));

        fond.add(construireEntete(), BorderLayout.NORTH);
        fond.add(construireContenu(), BorderLayout.CENTER);

        setContentPane(fond);
    }

    private JPanel construireEntete() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 18, 0));

        JPanel blocTexte = new JPanel();
        blocTexte.setOpaque(false);
        blocTexte.setLayout(new BoxLayout(blocTexte, BoxLayout.Y_AXIS));

        JLabel titre = new JLabel("GESTION DES SÉANCES");
        titre.setFont(new Font("SansSerif", Font.BOLD, 22));
        titre.setForeground(COULEUR_TEXTE);

        JLabel sousTitre = new JLabel(
                "Planification, capacité et suivi des participations"
        );
        sousTitre.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sousTitre.setForeground(COULEUR_SOUS_TEXTE);

        blocTexte.add(titre);
        blocTexte.add(Box.createVerticalStrut(2));
        blocTexte.add(sousTitre);

        JLabel badge = new JLabel("ACTIVITÉ : " + activite.getNom().toUpperCase());
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setForeground(COULEUR_ACCENT);
        badge.setBorder(new CompoundBorder(
                new LineBorder(new Color(175, 255, 0, 120), 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));

        header.add(blocTexte, BorderLayout.WEST);
        header.add(badge, BorderLayout.EAST);

        return header;
    }

    private JPanel construireContenu() {
        JPanel conteneur = new JPanel(new GridBagLayout());
        conteneur.setOpaque(false);

        JPanel carte = new JPanel(new BorderLayout(0, 14)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COULEUR_FOND_CARTE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 34, 34);

                g2.setColor(new Color(175, 255, 0, 55));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 34, 34);

                g2.dispose();
            }
        };
        carte.setOpaque(false);
        carte.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel enteteCarte = new JPanel(new BorderLayout());
        enteteCarte.setOpaque(false);

        JPanel bloc = new JPanel();
        bloc.setOpaque(false);
        bloc.setLayout(new BoxLayout(bloc, BoxLayout.Y_AXIS));

        JLabel titreCarte = new JLabel("Liste des séances");
        titreCarte.setFont(new Font("SansSerif", Font.BOLD, 28));
        titreCarte.setForeground(COULEUR_TEXTE);

        JLabel sousTitreCarte = new JLabel("Double-cliquez sur une ligne pour modifier une séance");
        sousTitreCarte.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sousTitreCarte.setForeground(COULEUR_SOUS_TEXTE);

        bloc.add(titreCarte);
        bloc.add(Box.createVerticalStrut(6));
        bloc.add(sousTitreCarte);

        JLabel note = new JLabel("Sécurité • Suivi • Capacité");
        note.setFont(new Font("SansSerif", Font.PLAIN, 11));
        note.setForeground(COULEUR_ACCENT);
        note.setBorder(new CompoundBorder(
                new LineBorder(new Color(175, 255, 0, 100), 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));

        enteteCarte.add(bloc, BorderLayout.WEST);
        enteteCarte.add(note, BorderLayout.EAST);

        carte.add(enteteCarte, BorderLayout.NORTH);
        carte.add(construireTable(), BorderLayout.CENTER);
        carte.add(construireBoutons(), BorderLayout.SOUTH);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        conteneur.add(carte, gbc);

        return conteneur;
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

        // IMPORTANT : permet au tableau de prendre toute la largeur disponible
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

        // Largeurs de base : elles seront redimensionnées automatiquement
        int[] w = {55, 140, 95, 95, 190, 90, 140};
        for (int i = 0; i < w.length; i++) {
            TableColumn col = table.getColumnModel().getColumn(i);
            col.setPreferredWidth(w[i]);
            col.setMinWidth(50);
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

                if (col == 0 || col == 1 || col == 2 || col == 3 || col == 5 || col == 6) {
                    setHorizontalAlignment(CENTER);
                } else {
                    setHorizontalAlignment(LEFT);
                }

                if (col == 5) {
                    setForeground(new Color(170, 170, 175));
                }

                if (col == 6 && v instanceof Integer) {
                    int places = (Integer) v;
                    setFont(getFont().deriveFont(Font.BOLD));

                    if (places == 0) {
                        setText("Complet");
                        setForeground(C_ROUGE);
                    } else if (places <= 5) {
                        setForeground(C_ORANGE);
                    } else {
                        setForeground(C_VERT);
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
                if (e.getClickCount() == 2) {
                    onModifier();
                }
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

        return sc;
    }

    private JPanel construireBoutons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(16, 0, 0, 0));

        p.add(btn("＋ Ajouter séance", COULEUR_ACCENT, COULEUR_ACCENT_SURVOL, Color.BLACK,
                e -> ouvrirForm(null)));

        p.add(btn("✎ Modifier", new Color(30, 30, 34), new Color(40, 40, 46), COULEUR_TEXTE,
                e -> onModifier()));

        p.add(btn("✕ Supprimer", new Color(30, 30, 34), new Color(50, 30, 30), C_ROUGE,
                e -> onSupprimer()));

        p.add(btn("Fermer", new Color(24, 24, 26), new Color(36, 36, 40), COULEUR_TEXTE,
                e -> dispose()));

        return p;
    }

    public void chargerDonnees() {
        try {
            seances = ctrl.obtenirSeancesParActivite(activite.getId());
            modele.setRowCount(0);

            for (Seance s : seances) {
                int placesRestantes = 0;
                try {
                    placesRestantes = participationDAO.getPlacesRestantes(s.getId(), s.getCapacite());
                } catch (DAOException ignored) {
                }

                modele.addRow(new Object[]{
                        s.getId(),
                        s.getDate().toString(),
                        s.getTempsDebut().toString(),
                        s.getTempsFin().toString(),
                        s.getSalle().getLibelle(),
                        s.getCapacite(),
                        placesRestantes
                });
            }
        } catch (ControllerException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onModifier() {
        Seance s = getSelection();
        if (s == null) {
            info("Sélectionnez une séance.");
            return;
        }
        ouvrirForm(s);
    }

    private void onSupprimer() {
        Seance s = getSelection();
        if (s == null) {
            info("Sélectionnez une séance à supprimer.");
            return;
        }

        int rep = JOptionPane.showConfirmDialog(
                this,
                "Supprimer la séance du " + s.getDate() + " (" + s.getSalle().getLibelle() + ") ?\n" +
                        "Les participations associées seront supprimées.",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (rep != JOptionPane.YES_OPTION) return;

        try {
            ctrl.supprimerSeance(s.getId());
            chargerDonnees();
        } catch (ControllerException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ouvrirForm(Seance seance) {
        new SeanceFormView(this, activite, seance).setVisible(true);
        chargerDonnees();
    }

    private Seance getSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || seances == null) return null;

        int id = (Integer) modele.getValueAt(row, 0);
        return seances.stream()
                .filter(s -> s.getId() == id)
                .findFirst()
                .orElse(null);
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    private JButton btn(String lbl, Color bg, Color hover, Color fg, java.awt.event.ActionListener a) {
        JButton b = new JButton(lbl);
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
        b.addActionListener(a);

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