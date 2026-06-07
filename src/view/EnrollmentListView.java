package view;

import controller.ActiviteController;
import controller.ControllerException;
import controller.InscriptionController;
import DAO.MembreDAO;
import DAO.ActiviteDAO;
import DAO.DAOException;
import model.Activite;
import model.Inscription;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Panel gestion des inscriptions — Style OmaAz FitConnect
 */
public class EnrollmentListView extends JPanel {

    private final JFrame parent;

    private final InscriptionController inscCtrl =
            new InscriptionController();

    private final ActiviteController actCtrl =
            new ActiviteController();

    private JTable table;
    private DefaultTableModel modele;

    private boolean chargementEnCours = false;

    private JComboBox<String> filtreActivite;
    private JComboBox<String> filtreStatut;

    private List<Inscription> inscriptions;
    private List<Activite> activites;

    private static final String[] COLS = {
            "#",
            "Membre",
            "Activité",
            "Date demande",
            "Statut"
    };

    // ── Palette thème sombre / vert néon ───────────────────────────────
    private static final Color COULEUR_FOND =
            new Color(8, 8, 10);

    private static final Color COULEUR_FOND_CARTE =
            new Color(18, 18, 20);

    private static final Color COULEUR_ACCENT =
            new Color(175, 255, 0);

    private static final Color COULEUR_ACCENT_SURVOL =
            new Color(145, 230, 0);

    private static final Color COULEUR_TEXTE =
            Color.WHITE;

    private static final Color COULEUR_SOUS_TEXTE =
            new Color(190, 190, 190);

    private static final Color COULEUR_TABLE_HEADER =
            new Color(24, 24, 27);

    private static final Color COULEUR_TABLE_LIGNE =
            new Color(20, 20, 22);

    private static final Color COULEUR_TABLE_LIGNE_ALT =
            new Color(28, 28, 31);

    private static final Color COULEUR_TABLE_SELECTION =
            new Color(40, 70, 10);

    private static final Color C_VERT =
            new Color(120, 255, 120);

    private static final Color C_ROUGE =
            new Color(255, 90, 90);

    private static final Color C_ORANGE =
            new Color(255, 180, 60);

    public EnrollmentListView(JFrame parent) {

        this.parent = parent;

        setLayout(new BorderLayout(0, 14));

        setOpaque(false);

        add(construireFiltres(), BorderLayout.NORTH);
        add(construireTable(), BorderLayout.CENTER);
        add(construireBoutons(), BorderLayout.SOUTH);
        UIManager.put("ComboBox.background", new Color(30, 30, 32));
        UIManager.put("ComboBox.foreground", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", COULEUR_ACCENT);
        UIManager.put("ComboBox.selectionForeground", Color.BLACK);

        chargerDonnees();
    }

    private JPanel construireFiltres() {

        JPanel barre = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 0)
        );

        barre.setOpaque(false);

        // ── Label activité ────────────────────────────────────────────
        JLabel lblActivite = new JLabel("Activité");
        lblActivite.setFont(new Font(
                "SansSerif",
                Font.BOLD,
                12
        ));

        lblActivite.setForeground(COULEUR_ACCENT);

        // ── Combo activité ────────────────────────────────────────────
        filtreActivite = new JComboBox<>();

        styliserCombo(filtreActivite);

        filtreActivite.addItem("Toutes les activités");

        // ── Label statut ──────────────────────────────────────────────
        JLabel lblStatut = new JLabel("Statut");

        lblStatut.setFont(new Font(
                "SansSerif",
                Font.BOLD,
                12
        ));

        lblStatut.setForeground(COULEUR_ACCENT);

        // ── Combo statut ──────────────────────────────────────────────
        filtreStatut = new JComboBox<>(
                new String[]{
                        "Tous les statuts",
                        "En attente",
                        "Acceptée",
                        "Refusée"
                }
        );

        styliserCombo(filtreStatut);

        // ── Events ────────────────────────────────────────────────────
        filtreActivite.addActionListener(
                e -> appliquerFiltre()
        );

        filtreStatut.addActionListener(
                e -> appliquerFiltre()
        );

        barre.add(lblActivite);
        barre.add(filtreActivite);

        barre.add(Box.createHorizontalStrut(10));

        barre.add(lblStatut);
        barre.add(filtreStatut);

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

        table.setFont(new Font(
                "SansSerif",
                Font.PLAIN,
                13
        ));

        table.setRowHeight(36);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(false);

        table.setIntercellSpacing(new Dimension(0, 0));

        table.setFillsViewportHeight(true);

        table.setGridColor(new Color(35, 35, 38));

        table.setBackground(COULEUR_TABLE_LIGNE);

        table.setForeground(COULEUR_TEXTE);

        table.setSelectionBackground(
                COULEUR_TABLE_SELECTION
        );

        table.setSelectionForeground(Color.WHITE);

        table.setBorder(null);

        // Important : remplir toute la largeur
        table.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS
        );

        JTableHeader header = table.getTableHeader();

        header.setReorderingAllowed(false);

        header.setPreferredSize(new Dimension(0, 40));

        header.setDefaultRenderer(
                new DefaultTableCellRenderer() {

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

                        setFont(new Font(
                                "SansSerif",
                                Font.BOLD,
                                12
                        ));

                        setHorizontalAlignment(CENTER);

                        setBorder(
                                BorderFactory.createCompoundBorder(
                                        BorderFactory.createMatteBorder(
                                                0,
                                                0,
                                                1,
                                                1,
                                                new Color(45, 45, 48)
                                        ),
                                        new EmptyBorder(
                                                10,
                                                8,
                                                10,
                                                8
                                        )
                                )
                        );

                        return this;
                    }
                }
        );

        int[] largeurs = {50, 240, 220, 140, 130};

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

                            setBackground(
                                    COULEUR_TABLE_SELECTION
                            );

                            setForeground(Color.WHITE);

                        } else {

                            setBackground(
                                    row % 2 == 0
                                            ? COULEUR_TABLE_LIGNE
                                            : COULEUR_TABLE_LIGNE_ALT
                            );

                            setForeground(COULEUR_TEXTE);
                        }

                        setFont(new Font(
                                "SansSerif",
                                Font.PLAIN,
                                13
                        ));

                        setBorder(
                                BorderFactory.createEmptyBorder(
                                        0,
                                        10,
                                        0,
                                        10
                                )
                        );

                        if (col == 0 || col == 4) {

                            setHorizontalAlignment(CENTER);

                        } else {

                            setHorizontalAlignment(LEFT);
                        }

                        // Style statut
                        if (col == 4) {

                            String s = String.valueOf(val);

                            setFont(
                                    getFont().deriveFont(Font.BOLD)
                            );

                            if ("Acceptée".equals(s)) {

                                setForeground(C_VERT);

                            } else if ("Refusée".equals(s)) {

                                setForeground(C_ROUGE);

                            } else {

                                setForeground(C_ORANGE);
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

        JScrollPane scroll = new JScrollPane(table);

        scroll.setBorder(new CompoundBorder(
                new LineBorder(
                        new Color(70, 70, 72),
                        1,
                        true
                ),
                new EmptyBorder(0, 0, 0, 0)
        ));

        scroll.getViewport()
                .setBackground(COULEUR_FOND_CARTE);

        scroll.setBackground(COULEUR_FOND_CARTE);

        scroll.setOpaque(false);

        return scroll;
    }

    private JPanel construireBoutons() {

        JPanel barre = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );

        barre.setOpaque(false);

        barre.add(
                creerBtn(
                        "✔ Valider",
                        COULEUR_ACCENT,
                        COULEUR_ACCENT_SURVOL,
                        Color.BLACK,
                        e -> onChangerStatut(true)
                )
        );

        barre.add(
                creerBtn(
                        "✘ Refuser",
                        new Color(35, 35, 38),
                        new Color(55, 40, 20),
                        C_ORANGE,
                        e -> onChangerStatut(false)
                )
        );

        barre.add(
                creerBtn(
                        "✕ Supprimer",
                        new Color(35, 35, 38),
                        new Color(55, 25, 25),
                        C_ROUGE,
                        e -> onSupprimer()
                )
        );

        return barre;
    }

    public void chargerDonnees() {

        try {

            chargementEnCours = true;

            activites =
                    actCtrl.obtenirToutesLesActivites();

            String activiteSelectionnee =
                    (String) filtreActivite.getSelectedItem();

            String statutSelectionne =
                    (String) filtreStatut.getSelectedItem();

            filtreActivite.removeAllItems();

            filtreActivite.addItem(
                    "Toutes les activités"
            );

            activites.forEach(
                    a -> filtreActivite.addItem(a.getNom())
            );

            if (activiteSelectionnee != null) {

                for (int i = 0;
                     i < filtreActivite.getItemCount();
                     i++) {

                    if (filtreActivite
                            .getItemAt(i)
                            .equals(activiteSelectionnee)) {

                        filtreActivite.setSelectedIndex(i);

                        break;
                    }
                }
            }

            if (statutSelectionne != null) {

                for (int i = 0;
                     i < filtreStatut.getItemCount();
                     i++) {

                    if (filtreStatut
                            .getItemAt(i)
                            .equals(statutSelectionne)) {

                        filtreStatut.setSelectedIndex(i);

                        break;
                    }
                }
            }

            inscriptions =
                    inscCtrl.getToutesLesInscriptions();

            chargementEnCours = false;

            appliquerFiltre();

        } catch (ControllerException e) {

            chargementEnCours = false;

            JOptionPane.showMessageDialog(
                    parent,
                    e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void appliquerFiltre() {

        if (chargementEnCours || inscriptions == null)
            return;

        int idxActivite =
                filtreActivite.getSelectedIndex();

        String statut =
                (String) filtreStatut.getSelectedItem();

        List<Inscription> filtre =
                inscriptions.stream().filter(i -> {

                    boolean okActivite =
                            idxActivite == 0
                                    || (
                                    activites != null
                                            && idxActivite - 1 < activites.size()
                                            && activites.get(
                                            idxActivite - 1
                                    ).getId() == i.getActiviteId()
                            );

                    boolean okStatut =
                            "Tous les statuts".equals(statut)
                                    || i.getStatut()
                                    .getLibelle()
                                    .equals(statut);

                    return okActivite && okStatut;

                }).collect(
                        java.util.stream.Collectors.toList()
                );

        remplirModele(filtre);
    }

    private void remplirModele(List<Inscription> liste) {

        modele.setRowCount(0);

        if (liste == null) return;

        MembreDAO membreDAO = new MembreDAO();

        ActiviteDAO activiteDAO = new ActiviteDAO();

        for (Inscription ins : liste) {

            String nomMembre = "?";

            String nomActivite = "?";

            try {

                var m = membreDAO.trouverParId(
                        ins.getMembreId()
                );

                var a = activiteDAO.trouverParId(
                        ins.getActiviteId()
                );

                if (m != null)
                    nomMembre = m.getNomComplet();

                if (a != null)
                    nomActivite = a.getNom();

            } catch (DAOException ignored) {}

            modele.addRow(new Object[]{
                    ins.getId(),
                    nomMembre,
                    nomActivite,
                    ins.getDateDemande() != null
                            ? ins.getDateDemande().toString()
                            : "—",
                    ins.getStatut().getLibelle()
            });
        }
    }

    private void onChangerStatut(boolean valider) {

        Inscription ins = getSelection();

        if (ins == null) {

            info("Sélectionnez une inscription.");

            return;
        }

        String action =
                valider ? "valider" : "refuser";

        int rep = JOptionPane.showConfirmDialog(
                parent,
                "Voulez-vous " + action
                        + " cette inscription ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (rep != JOptionPane.YES_OPTION)
            return;

        try {

            if (valider)
                inscCtrl.validerInscription(ins.getId());

            else
                inscCtrl.refuserInscription(ins.getId());

            chargerDonnees();

            info(
                    "Inscription "
                            + (
                            valider
                                    ? "validée"
                                    : "refusée"
                    )
                            + "."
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

    private void onSupprimer() {

        Inscription ins = getSelection();

        if (ins == null) {

            info(
                    "Sélectionnez une inscription à supprimer."
            );

            return;
        }

        int rep = JOptionPane.showConfirmDialog(
                parent,
                "Supprimer définitivement cette inscription ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (rep != JOptionPane.YES_OPTION)
            return;

        try {

            inscCtrl.supprimerInscription(ins.getId());

            chargerDonnees();

            info("Inscription supprimée.");

        } catch (ControllerException e) {

            JOptionPane.showMessageDialog(
                    parent,
                    e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private Inscription getSelection() {

        int row = table.getSelectedRow();

        if (row < 0 || inscriptions == null)
            return null;

        int id = (Integer) modele.getValueAt(row, 0);

        return inscriptions.stream()
                .filter(i -> i.getId() == id)
                .findFirst()
                .orElse(null);
    }

    private void info(String msg) {

        JOptionPane.showMessageDialog(
                parent,
                msg,
                "Information",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void styliserCombo(JComboBox<String> combo) {

        combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        combo.setEditable(false);
        combo.setOpaque(true);

        combo.setBackground(new Color(30, 30, 32));
        combo.setForeground(Color.WHITE);

        combo.setFocusable(false);
        combo.setPreferredSize(new Dimension(220, 40));
        combo.setMaximumSize(new Dimension(220, 40));

        ;

        combo.setRenderer(new ListCellRenderer<String>() {
            private final JLabel label = new JLabel();

            @Override
            public Component getListCellRendererComponent(
                    JList<? extends String> list,
                    String value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                label.setText(value == null ? "" : value);
                label.setFont(new Font("SansSerif", Font.PLAIN, 13));
                label.setOpaque(true);

                if (isSelected) {
                    label.setBackground(COULEUR_ACCENT);
                    label.setForeground(Color.BLACK);
                } else {
                    label.setBackground(new Color(30, 30, 32));
                    label.setForeground(Color.WHITE);
                }

                label.setBorder(new EmptyBorder(6, 10, 6, 10));
                return label;
            }
        });
    }

    // ── Bouton stylisé ────────────────────────────────────────────────
    private JButton creerBtn(
            String label,
            Color bg,
            Color hover,
            Color fg,
            java.awt.event.ActionListener action
    ) {

        JButton btn = new JButton(label);

        btn.setFont(new Font(
                "SansSerif",
                Font.BOLD,
                12
        ));

        btn.setBackground(bg);

        btn.setForeground(fg);

        btn.setFocusPainted(false);

        btn.setBorderPainted(false);

        btn.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        btn.setOpaque(true);

        btn.setContentAreaFilled(true);

        btn.setBorder(new CompoundBorder(
                new LineBorder(
                        new Color(175, 255, 0, 70),
                        1,
                        true
                ),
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