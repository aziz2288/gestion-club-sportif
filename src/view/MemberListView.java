package view;

import controller.ControllerException;
import controller.MembreController;
import model.Membre;
import util.SessionManager;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class MemberListView extends JPanel {

    private final JFrame parent;
    private final MembreController ctrl = new MembreController();

    private JTable table;
    private DefaultTableModel modele;
    private JTextField champRecherche;
    private List<Membre> membres;

    private static final String[] COLONNES = {
            "#", "Login", "Nom complet", "Email", "Téléphone", "Âge", "Rôle"
    };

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

    private static final Color C_SUCCES = new Color(120, 255, 120);
    private static final Color C_DANGER = new Color(255, 90, 90);

    public MemberListView(JFrame parent) {

        this.parent = parent;

        setLayout(new BorderLayout(0, 12));
        setOpaque(false);

        add(construireBarreOutils(), BorderLayout.NORTH);
        add(construireTable(), BorderLayout.CENTER);

        chargerDonnees();
    }

    private JPanel construireBarreOutils() {

        JPanel barre = new JPanel(new BorderLayout(12, 0));
        barre.setOpaque(false);
        barre.setBorder(new EmptyBorder(0, 0, 10, 0));

        // ── Champ recherche ────────────────────────────────────────────
        JPanel blocRecherche = new JPanel();
        blocRecherche.setOpaque(false);
        blocRecherche.setLayout(new BoxLayout(blocRecherche, BoxLayout.Y_AXIS));

        JLabel lblRecherche = new JLabel("Rechercher");
        lblRecherche.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblRecherche.setForeground(COULEUR_ACCENT);
        lblRecherche.setAlignmentX(Component.LEFT_ALIGNMENT);

        champRecherche = new JTextField();
        champRecherche.setFont(new Font("SansSerif", Font.PLAIN, 13));
        champRecherche.setForeground(COULEUR_TEXTE);
        champRecherche.setCaretColor(COULEUR_ACCENT);
        champRecherche.setBackground(new Color(30, 30, 32));

        champRecherche.setToolTipText(
                "Rechercher par nom, login ou email..."
        );

        champRecherche.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(70, 70, 72), 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));

        champRecherche.setMaximumSize(new Dimension(
                Integer.MAX_VALUE,
                42
        ));

        champRecherche.setAlignmentX(Component.LEFT_ALIGNMENT);

        champRecherche.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent e) {

                champRecherche.setBorder(
                        BorderFactory.createCompoundBorder(
                                new LineBorder(COULEUR_ACCENT, 2, true),
                                new EmptyBorder(9, 11, 9, 11)
                        )
                );
            }

            @Override
            public void focusLost(FocusEvent e) {

                champRecherche.setBorder(
                        BorderFactory.createCompoundBorder(
                                new LineBorder(new Color(70, 70, 72), 1, true),
                                new EmptyBorder(10, 12, 10, 12)
                        )
                );
            }
        });

        champRecherche.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

                    public void insertUpdate(javax.swing.event.DocumentEvent e) {
                        filtrer();
                    }

                    public void removeUpdate(javax.swing.event.DocumentEvent e) {
                        filtrer();
                    }

                    public void changedUpdate(javax.swing.event.DocumentEvent e) {
                        filtrer();
                    }
                });

        blocRecherche.add(lblRecherche);
        blocRecherche.add(Box.createVerticalStrut(6));
        blocRecherche.add(champRecherche);

        // ── Boutons ────────────────────────────────────────────────────
        JPanel boutons = new JPanel(new FlowLayout(
                FlowLayout.RIGHT,
                8,
                0
        ));

        boutons.setOpaque(false);

        boutons.add(
                creerBtn(
                        "＋ Ajouter",
                        COULEUR_ACCENT,
                        COULEUR_ACCENT_SURVOL,
                        Color.BLACK,
                        e -> ouvrirFormulaire(null)
                )
        );

        boutons.add(
                creerBtn(
                        "✎ Modifier",
                        new Color(30, 30, 34),
                        new Color(40, 40, 46),
                        COULEUR_TEXTE,
                        e -> onModifier()
                )
        );

        boutons.add(
                creerBtn(
                        "✕ Supprimer",
                        new Color(30, 30, 34),
                        new Color(50, 30, 30),
                        C_DANGER,
                        e -> onSupprimer()
                )
        );

        barre.add(blocRecherche, BorderLayout.CENTER);
        barre.add(boutons, BorderLayout.EAST);

        return barre;
    }

    private JScrollPane construireTable() {

        modele = new DefaultTableModel(COLONNES, 0) {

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

        // Important : remplir toute la largeur
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader header = table.getTableHeader();

        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 40));

        header.setDefaultRenderer(new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable t,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column
            ) {

                super.getTableCellRendererComponent(
                        t,
                        value,
                        isSelected,
                        hasFocus,
                        row,
                        column
                );

                setOpaque(true);

                setBackground(COULEUR_TABLE_HEADER);
                setForeground(COULEUR_TEXTE);

                setFont(new Font("SansSerif", Font.BOLD, 12));

                setHorizontalAlignment(CENTER);

                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0,
                                0,
                                1,
                                1,
                                new Color(45, 45, 48)
                        ),
                        new EmptyBorder(10, 8, 10, 8)
                ));

                return this;
            }
        });

        int[] largeurs = {50, 120, 220, 260, 150, 70, 100};

        for (int i = 0; i < largeurs.length; i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(largeurs[i]);
        }

        DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                            JTable t,
                            Object val,
                            boolean sel,
                            boolean foc,
                            int row,
                            int col
                    ) {

                        super.getTableCellRendererComponent(
                                t,
                                val,
                                sel,
                                foc,
                                row,
                                col
                        );

                        if (sel) {

                            setBackground(COULEUR_TABLE_SELECTION);
                            setForeground(Color.WHITE);

                        } else {

                            setBackground(
                                    row % 2 == 0
                                            ? COULEUR_TABLE_LIGNE
                                            : COULEUR_TABLE_LIGNE_ALT
                            );

                            setForeground(COULEUR_TEXTE);
                        }

                        setFont(new Font("SansSerif", Font.PLAIN, 13));

                        setBorder(
                                BorderFactory.createEmptyBorder(
                                        0,
                                        10,
                                        0,
                                        10
                                )
                        );

                        if (col == 0 || col == 5 || col == 6) {

                            setHorizontalAlignment(CENTER);

                        } else {

                            setHorizontalAlignment(LEFT);
                        }

                        // Style colonne rôle
                        if (col == 6) {

                            String role = String.valueOf(val);

                            setFont(getFont().deriveFont(Font.BOLD));

                            if ("Admin".equalsIgnoreCase(role)) {

                                setForeground(COULEUR_ACCENT);

                            } else {

                                setForeground(C_SUCCES);
                            }
                        }

                        return this;
                    }
                };

        for (int i = 0; i < table.getColumnCount(); i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(renderer);
        }

        // Double clic → modifier
        table.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                if (e.getClickCount() == 2) {

                    onModifier();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);

        scroll.setBorder(new CompoundBorder(
                new LineBorder(new Color(70, 70, 72), 1, true),
                new EmptyBorder(0, 0, 0, 0)
        ));

        scroll.getViewport().setBackground(COULEUR_FOND_CARTE);

        scroll.setBackground(COULEUR_FOND_CARTE);

        scroll.setOpaque(false);

        return scroll;
    }

    /** Recharge les données */
    public void chargerDonnees() {

        try {

            membres = ctrl.obtenirTousLesMembres();

            remplirModele(membres);

        } catch (ControllerException e) {

            JOptionPane.showMessageDialog(
                    parent,
                    e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /** Filtrer */
    private void filtrer() {

        String terme = champRecherche
                .getText()
                .toLowerCase()
                .trim();

        if (terme.isEmpty() || membres == null) {

            remplirModele(membres);
            return;
        }

        List<Membre> filtre = membres.stream()
                .filter(m ->
                        m.getNomComplet().toLowerCase().contains(terme)
                                || m.getLogin().toLowerCase().contains(terme)
                                || m.getEmail().toLowerCase().contains(terme)
                )
                .collect(java.util.stream.Collectors.toList());

        remplirModele(filtre);
    }

    /** Remplir tableau */
    private void remplirModele(List<Membre> liste) {

        modele.setRowCount(0);

        if (liste == null) return;

        for (Membre m : liste) {

            modele.addRow(new Object[]{
                    m.getId(),
                    m.getLogin(),
                    m.getNomComplet(),
                    m.getEmail(),
                    m.getTelephone() != null
                            ? m.getTelephone()
                            : "—",
                    m.getAge(),
                    m.isEstAdmin()
                            ? "Admin"
                            : "Membre"
            });
        }
    }

    private void onModifier() {

        Membre m = getMembreSelectionne();

        if (m == null) {

            JOptionPane.showMessageDialog(
                    parent,
                    "Sélectionnez un membre à modifier.",
                    "Information",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        ouvrirFormulaire(m);
    }

    private void onSupprimer() {

        Membre m = getMembreSelectionne();

        if (m == null) {

            JOptionPane.showMessageDialog(
                    parent,
                    "Sélectionnez un membre à supprimer.",
                    "Information",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        int rep = JOptionPane.showConfirmDialog(
                parent,
                "Supprimer le membre '" + m.getNomComplet()
                        + "' ?\nSes inscriptions seront aussi supprimées.",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (rep != JOptionPane.YES_OPTION) return;

        try {

            int adminId = SessionManager
                    .getInstance()
                    .getMembreCourant()
                    .getId();

            ctrl.supprimerMembre(m.getId(), adminId);

            chargerDonnees();

            JOptionPane.showMessageDialog(
                    parent,
                    "Membre supprimé.",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (ControllerException e) {

            JOptionPane.showMessageDialog(
                    parent,
                    e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void ouvrirFormulaire(Membre membre) {

        MemberFormView form = new MemberFormView(parent, membre);

        form.setVisible(true);

        chargerDonnees();
    }

    private Membre getMembreSelectionne() {

        int row = table.getSelectedRow();

        if (row < 0 || membres == null) return null;

        int id = (Integer) modele.getValueAt(row, 0);

        return membres.stream()
                .filter(m -> m.getId() == id)
                .findFirst()
                .orElse(null);
    }

    /** Bouton stylisé */
    private JButton creerBtn(
            String label,
            Color bg,
            Color hover,
            Color fg,
            java.awt.event.ActionListener action
    ) {

        JButton btn = new JButton(label);

        btn.setFont(new Font("SansSerif", Font.BOLD, 12));

        btn.setBackground(bg);
        btn.setForeground(fg);

        btn.setFocusPainted(false);
        btn.setBorderPainted(false);

        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.setOpaque(true);
        btn.setContentAreaFilled(true);

        btn.setBorder(new CompoundBorder(
                new LineBorder(new Color(175, 255, 0, 70), 1, true),
                new EmptyBorder(10, 16, 10, 16)
        ));

        btn.addActionListener(action);

        btn.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                btn.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {

                btn.setBackground(bg);
            }
        });

        return btn;
    }
}